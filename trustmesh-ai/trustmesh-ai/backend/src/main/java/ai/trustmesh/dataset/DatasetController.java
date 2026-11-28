package ai.trustmesh.dataset;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.zip.*;
@RestController
@RequestMapping("/api/v1/datasets")
public class DatasetController {
 private final JdbcTemplate jdbc;
 private static final int MAX_ENTRIES=20000;
 private static final long MAX_EXPANDED=2L*1024*1024*1024;
 public DatasetController(JdbcTemplate jdbc){this.jdbc=jdbc;}
 private UUID org(String header){try{return UUID.fromString(header);}catch(Exception e){throw new IllegalArgumentException("Valid X-Organization-Id header required");}}
 @PostMapping public Map<String,Object> create(@RequestHeader("X-Organization-Id") String org,@RequestBody Map<String,String> b){
  String name=b.getOrDefault("name","").trim(); if(name.isBlank())throw new IllegalArgumentException("Dataset name required");
  return jdbc.queryForMap("insert into dataset.datasets(organization_id,name,description,created_by) values (?,?,?,?) returning id,name,created_at",org(org),name,b.getOrDefault("description",""),b.getOrDefault("createdBy","local-user"));
 }
 @GetMapping public List<Map<String,Object>> list(@RequestHeader("X-Organization-Id") String org){
  return jdbc.queryForList("select id,name,description,created_at from dataset.datasets where organization_id=? order by created_at desc",org(org));
 }
 @GetMapping("/{id}/versions") public List<Map<String,Object>> versions(@RequestHeader("X-Organization-Id") String org,@PathVariable UUID id){
  return jdbc.queryForList("select id,version_number,merkle_root,algorithm_version,file_count,total_bytes,created_at from dataset.dataset_versions where organization_id=? and dataset_id=? order by version_number desc",org(org),id);
 }
 @PostMapping("/{id}/versions") public Map<String,Object> upload(@RequestHeader("X-Organization-Id") String org,@PathVariable UUID id,@RequestParam("file") MultipartFile file) throws Exception {
  UUID oid=org(org); if(file.isEmpty()||!file.getOriginalFilename().toLowerCase(Locale.ROOT).endsWith(".zip"))throw new IllegalArgumentException("Upload a non-empty ZIP archive");
  Integer exists=jdbc.queryForObject("select count(*) from dataset.datasets where id=? and organization_id=?",Integer.class,id,oid);
  if(exists==null||exists==0)throw new NoSuchElementException("Dataset not found");
  List<Map<String,Object>> manifest=new ArrayList<>(); long total=0; int count=0;
  try(ZipInputStream zin=new ZipInputStream(new BufferedInputStream(file.getInputStream()))){
   ZipEntry entry;
   while((entry=zin.getNextEntry())!=null){
    if(++count>MAX_ENTRIES)throw new IllegalArgumentException("Archive entry limit exceeded");
    String raw=entry.getName().replace('\\','/');
    Path normalized=Path.of(raw).normalize();
    if(raw.startsWith("/")||normalized.isAbsolute()||normalized.startsWith("..")||raw.contains("../")||entry.isDirectory()) { if(entry.isDirectory())continue; throw new IllegalArgumentException("Unsafe archive path: "+raw); }
    MessageDigest md=MessageDigest.getInstance("SHA-256"); long size=0; byte[] buf=new byte[65536]; int n;
    while((n=zin.read(buf))!=-1){size+=n;total+=n;if(total>MAX_EXPANDED)throw new IllegalArgumentException("Expanded archive limit exceeded");md.update(buf,0,n);}
    Map<String,Object> row=new LinkedHashMap<>();row.put("path",normalized.toString().replace('\\','/'));row.put("sha256",HexFormat.of().formatHex(md.digest()));row.put("size",size);manifest.add(row);
   }
  }
  if(manifest.isEmpty())throw new IllegalArgumentException("ZIP contains no files");
  String root=MerkleService.root(manifest);
  Integer next=jdbc.queryForObject("select coalesce(max(version_number),0)+1 from dataset.dataset_versions where dataset_id=?",Integer.class,id);
  String json=new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(manifest);
  return jdbc.queryForMap("insert into dataset.dataset_versions(organization_id,dataset_id,version_number,merkle_root,algorithm_version,file_count,total_bytes,manifest,created_by) values (?,?,?,?,?,?,?,?::jsonb,?) returning id,version_number,merkle_root,file_count,total_bytes,created_at",
    oid,id,next,root,"TM-MERKLE-1",manifest.size(),total,json,"local-user");
 }
 @PostMapping("/{datasetId}/versions/{versionId}/verify") public Map<String,Object> verify(@RequestHeader("X-Organization-Id") String org,@PathVariable UUID datasetId,@PathVariable UUID versionId){
  Map<String,Object> row=jdbc.queryForMap("select merkle_root,manifest from dataset.dataset_versions where organization_id=? and dataset_id=? and id=?",org(org),datasetId,versionId);
  try{
   Object parsed=new com.fasterxml.jackson.databind.ObjectMapper().readValue((String)row.get("manifest"),List.class);
   @SuppressWarnings("unchecked") List<Map<String,Object>> files=(List<Map<String,Object>>)parsed;
   String calculated=MerkleService.root(files); boolean valid=calculated.equals(row.get("merkle_root"));
   return Map.of("valid",valid,"storedMerkleRoot",row.get("merkle_root"),"calculatedMerkleRoot",calculated,"fileCount",files.size(),"algorithmVersion","TM-MERKLE-1");
  }catch(Exception e){throw new IllegalStateException("Manifest verification failed",e);}
 }
}

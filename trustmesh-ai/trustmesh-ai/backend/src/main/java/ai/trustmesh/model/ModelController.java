package ai.trustmesh.model;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.security.*;
import java.util.*;
@RestController
@RequestMapping("/api/v1/models")
public class ModelController {
 private final JdbcTemplate jdbc;
 private final KeyPair developmentKey;
 public ModelController(JdbcTemplate jdbc) throws Exception {this.jdbc=jdbc; KeyPairGenerator g=KeyPairGenerator.getInstance("Ed25519");developmentKey=g.generateKeyPair();}
 private UUID org(String h){try{return UUID.fromString(h);}catch(Exception e){throw new IllegalArgumentException("Valid X-Organization-Id header required");}}
 @PostMapping public Map<String,Object> create(@RequestHeader("X-Organization-Id") String org,@RequestBody Map<String,String>b){
  return jdbc.queryForMap("insert into model.models(organization_id,name,created_by) values (?,?,?) returning id,name,created_at",org(org),b.get("name"),"local-user");
 }
 @PostMapping("/{id}/versions") public Map<String,Object> upload(@RequestHeader("X-Organization-Id") String org,@PathVariable UUID id,@RequestParam("file") MultipartFile f)throws Exception{
  String n=Objects.requireNonNullElse(f.getOriginalFilename(),"model").toLowerCase(Locale.ROOT);
  String format=n.endsWith(".onnx")?"ONNX":n.endsWith(".safetensors")?"SAFETENSORS":null;
  if(format==null)throw new IllegalArgumentException("Only ONNX and Safetensors are accepted");
  String hash=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(f.getBytes()));
  Integer version=jdbc.queryForObject("select coalesce(max(version_number),0)+1 from model.model_versions where model_id=?",Integer.class,id);
  return jdbc.queryForMap("insert into model.model_versions(organization_id,model_id,version_number,format,sha256,file_name) values (?,?,?,?,?,?) returning id,version_number,format,sha256,file_name",
    org(org),id,version,format,hash,n);
 }
 @PostMapping("/{modelId}/versions/{versionId}/sign") public Map<String,Object> sign(@RequestHeader("X-Organization-Id") String org,@PathVariable UUID modelId,@PathVariable UUID versionId)throws Exception{
  Map<String,Object> v=jdbc.queryForMap("select sha256 from model.model_versions where organization_id=? and model_id=? and id=?",org(org),modelId,versionId);
  Signature s=Signature.getInstance("Ed25519");s.initSign(developmentKey.getPrivate());s.update(((String)v.get("sha256")).getBytes(java.nio.charset.StandardCharsets.UTF_8));
  String sig=Base64.getEncoder().encodeToString(s.sign());String kid="ephemeral-dev-key";
  jdbc.update("update model.model_versions set signature=?,signing_key_id=? where id=?",sig,kid,versionId);
  return Map.of("signature",sig,"keyId",kid,"algorithm","Ed25519","warning","Development-only ephemeral key; not approval and not durable across restarts");
 }
}

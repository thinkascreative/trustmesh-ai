package ai.trustmesh.dataset;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
public final class MerkleService {
 private MerkleService(){}
 public static String sha256(byte[] bytes) {
  try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)); }
  catch(Exception e){ throw new IllegalStateException(e); }
 }
 public static String root(List<Map<String,Object>> files) {
  if(files.isEmpty()) return sha256("TRUSTMESH_EMPTY_TREE_V1".getBytes(StandardCharsets.UTF_8));
  List<byte[]> level=new ArrayList<>();
  List<Map<String,Object>> sorted=new ArrayList<>(files);
  sorted.sort(Comparator.comparing(x->(String)x.get("path")));
  for(Map<String,Object> f:sorted) {
   String canonical=f.get("path")+"\n"+f.get("sha256")+"\n"+f.get("size");
   byte[] record=canonical.getBytes(StandardCharsets.UTF_8);
   byte[] leaf=new byte[record.length+1]; leaf[0]=0; System.arraycopy(record,0,leaf,1,record.length);
   try { level.add(MessageDigest.getInstance("SHA-256").digest(leaf)); } catch(Exception e){throw new IllegalStateException(e);}
  }
  try {
   MessageDigest d=MessageDigest.getInstance("SHA-256");
   while(level.size()>1){ List<byte[]> next=new ArrayList<>();
    for(int i=0;i<level.size();i+=2){ byte[] left=level.get(i), right=level.get(Math.min(i+1,level.size()-1));
     d.reset(); d.update((byte)1); d.update(left); d.update(right); next.add(d.digest()); }
    level=next;
   }
   return HexFormat.of().formatHex(level.get(0));
  } catch(Exception e){throw new IllegalStateException(e);}
 }
}

package ai.trustmesh.dataset;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
class MerkleServiceTest {
 @Test void deterministicRegardlessOfInputOrder(){
  var a=Map.<String,Object>of("path","b.jpg","sha256","bb","size",2);
  var b=Map.<String,Object>of("path","a.jpg","sha256","aa","size",1);
  assertEquals(MerkleService.root(List.of(a,b)),MerkleService.root(List.of(b,a)));
 }
 @Test void emptyTreeIsDeterministic(){assertEquals(MerkleService.root(List.of()),MerkleService.root(List.of()));}
 @Test void contentChangeChangesRoot(){
  var a=Map.<String,Object>of("path","a","sha256","aa","size",1);
  var b=Map.<String,Object>of("path","a","sha256","ab","size",1);
  assertNotEquals(MerkleService.root(List.of(a)),MerkleService.root(List.of(b)));
 }
}

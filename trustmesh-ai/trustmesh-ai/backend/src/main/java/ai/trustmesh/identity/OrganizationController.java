package ai.trustmesh.identity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController
@RequestMapping("/api/v1/organizations")
public class OrganizationController {
 private final JdbcTemplate jdbc;
 public OrganizationController(JdbcTemplate jdbc){this.jdbc=jdbc;}
 @PostMapping public Map<String,Object> create(@RequestBody Map<String,String> body){
  String name=body.getOrDefault("name","").trim(); if(name.isBlank()||name.length()>160) throw new IllegalArgumentException("Organization name is required (max 160 characters)");
  return jdbc.queryForMap("insert into identity.organizations(name) values (?) returning id, name, created_at",name);
 }
}

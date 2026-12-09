package org.example.student;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.InetAddress;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentRepository repo;

    @Value("${server.port}")
    private String port;

    @Value("${eureka.instance.instance-id}")
    private String instanceId;

    public StudentController(StudentRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Student> findAll() {
        return repo.findAll();
    }

    // Indique quelle instance a répondu : sert à prouver la répartition de charge
    @GetMapping("/instance")
    public Map<String, String> instance() throws Exception {
        Map<String, String> info = new LinkedHashMap<>();
        info.put("service", "ms-student-service");
        info.put("port", port);
        info.put("instanceId", instanceId);
        info.put("container", InetAddress.getLocalHost().getHostName());
        return info;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Student> findById(@PathVariable Long id) {
        return repo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Student create(@RequestBody Student student) {
        student.setId(null);
        return repo.save(student);
    }
}

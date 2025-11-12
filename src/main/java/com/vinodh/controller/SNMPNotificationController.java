package com.vinodh.controller;

import com.vinodh.entity.SNMPNotificationEntity;
import com.vinodh.repository.SNMPNotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/notifications")
public class SNMPNotificationController {

    @Autowired
    private SNMPNotificationRepository repository;

    @GetMapping
    public List<SNMPNotificationEntity> getAll() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<SNMPNotificationEntity> getById(@PathVariable String id) {
        Optional<SNMPNotificationEntity> notification = repository.findById(id);
        return notification.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }


    @PostMapping
    public SNMPNotificationEntity create(@RequestBody SNMPNotificationEntity entity) {
        entity.setProcessed(false);
        return repository.save(entity);
    }

    @PatchMapping("/{id}/processed")
    public ResponseEntity<SNMPNotificationEntity> markProcessed(@PathVariable String id,
                                                                @RequestParam boolean processed) {
        Optional<SNMPNotificationEntity> notification = repository.findById(id);
        if (notification.isPresent()) {
            SNMPNotificationEntity existing = notification.get();
            existing.setProcessed(processed);
            repository.save(existing);
            return ResponseEntity.ok(existing);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        if (repository.existsById(id))
        {
            repository.deleteById(id);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
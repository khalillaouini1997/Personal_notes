package com.kl.personaltaskmanager.repository;

import com.kl.personaltaskmanager.model.Task;
import com.kl.personaltaskmanager.model.TaskStatus;
import com.kl.personaltaskmanager.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {
    java.util.List<Task> findByOwner(User owner);

    Page<Task> findByOwner(User owner, Pageable pageable);

    Page<Task> findByOwnerAndStatus(User owner, TaskStatus status, Pageable pageable);

    Page<Task> findByOwnerAndTitleContainingIgnoreCase(User owner, String title, Pageable pageable);

    Page<Task> findByOwnerAndStatusAndTitleContainingIgnoreCase(User owner, TaskStatus status, String title, Pageable pageable);
}

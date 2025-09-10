package com.kl.personaltaskmanager.service;

import com.kl.personaltaskmanager.exception.ResourceNotFoundException;
import com.kl.personaltaskmanager.exception.UnauthorizedException;
import com.kl.personaltaskmanager.mapper.TaskMapper;
import com.kl.personaltaskmanager.model.Task;
import com.kl.personaltaskmanager.model.TaskStatus;
import com.kl.personaltaskmanager.model.User;
import com.kl.personaltaskmanager.model.dto.PagedResponse;
import com.kl.personaltaskmanager.model.dto.TaskCreateDTO;
import com.kl.personaltaskmanager.model.dto.TaskDTO;
import com.kl.personaltaskmanager.repository.TaskRepository;
import com.kl.personaltaskmanager.repository.UserRepository;
import com.kl.personaltaskmanager.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    // --- Constants for Error Messages ---
    private static final String USER_NOT_FOUND_MSG = "User not found with current credentials";
    private static final String TASK_NOT_FOUND_MSG = "Task not found with ID: ";
    private static final String UNAUTHORIZED_MSG = "User is not authorized to perform this action on the task";

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final TaskMapper taskMapper;

    @Override
    public TaskDTO createTask(TaskCreateDTO dto) {
        User currentUser = getCurrentUser();
        Task task = taskMapper.toEntity(dto);
        task.setOwner(currentUser);
        return taskMapper.toDTO(taskRepository.save(task));
    }

    @Override
    public List<TaskDTO> getTasksByUser() {
        User currentUser = getCurrentUser();
        return taskRepository.findByOwner(currentUser).stream()
                .map(taskMapper::toDTO)
                .toList(); // Using Stream.toList()
    }

    @Override
    public PagedResponse<TaskDTO> getTasksByUserPaged(Integer page, Integer size, String status, String search) {
        User currentUser = getCurrentUser();
        PageRequest pageable = PageRequest.of(page != null && page >= 0 ? page : 0, size != null && size > 0 ? size : 10);

        Page<Task> pageResult;
        boolean hasStatus = status != null && !status.isBlank();
        boolean hasSearch = search != null && !search.isBlank();

        if (hasStatus && hasSearch) {
            pageResult = taskRepository.findByOwnerAndStatusAndTitleContainingIgnoreCase(currentUser, parseStatus(status), search, pageable);
        } else if (hasStatus) {
            pageResult = taskRepository.findByOwnerAndStatus(currentUser, parseStatus(status), pageable);
        } else if (hasSearch) {
            pageResult = taskRepository.findByOwnerAndTitleContainingIgnoreCase(currentUser, search, pageable);
        } else {
            pageResult = taskRepository.findByOwner(currentUser, pageable);
        }

        List<TaskDTO> content = pageResult.getContent().stream().map(taskMapper::toDTO).toList();
        return new PagedResponse<>(content, pageResult.getNumber(), pageResult.getSize(), pageResult.getTotalElements(), pageResult.getTotalPages());
    }

    private TaskStatus parseStatus(String status) {
        try { return TaskStatus.valueOf(status.toUpperCase()); } catch (Exception e) { return TaskStatus.PENDING; }
    }

    @Override
    public TaskDTO getTaskById(Long taskId) {
        User currentUser = getCurrentUser();
        Task task = findTaskForCurrentUser(taskId, currentUser);
        return taskMapper.toDTO(task);
    }

    @Override
    public TaskDTO updateTask(Long taskId, TaskCreateDTO dto) {
        User currentUser = getCurrentUser();
        Task task = findTaskForCurrentUser(taskId, currentUser);

        // Update task properties
        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        task.setDueDate(dto.getDueDate());
        task.setStatus(taskMapper.stringToStatus(dto.getStatus()));

        return taskMapper.toDTO(taskRepository.save(task));
    }

    @Override
    public void deleteTask(Long taskId) {
        User currentUser = getCurrentUser();
        Task task = findTaskForCurrentUser(taskId, currentUser);
        taskRepository.delete(task);
    }

    // --- Private Helper Methods ---

    /**
     * Retrieves the currently authenticated user from the database.
     * Throws ResourceNotFoundException if the user cannot be found.
     */
    private User getCurrentUser() {
        String username = SecurityUtils.getCurrentUsername();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException(USER_NOT_FOUND_MSG));
    }

    /**
     * Finds a task by its ID and verifies that the provided user is the owner.
     * Throws ResourceNotFoundException if the task doesn't exist.
     * Throws UnauthorizedException if the user is not the owner.
     */
    private Task findTaskForCurrentUser(Long taskId, User user) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException(TASK_NOT_FOUND_MSG + taskId));

        if (!task.getOwner().getId().equals(user.getId())) {
            throw new UnauthorizedException(UNAUTHORIZED_MSG);
        }
        return task;
    }
}
package com.kl.personaltaskmanager.service;


import com.kl.personaltaskmanager.model.dto.PagedResponse;
import com.kl.personaltaskmanager.model.dto.TaskCreateDTO;
import com.kl.personaltaskmanager.model.dto.TaskDTO;

import java.util.List;

public interface TaskService {

    TaskDTO createTask(TaskCreateDTO dto);

    List<TaskDTO> getTasksByUser();

    PagedResponse<TaskDTO> getTasksByUserPaged(Integer page, Integer size, String status, String search);

    TaskDTO getTaskById(Long taskId);

    TaskDTO updateTask(Long taskId, TaskCreateDTO dto);

    void deleteTask(Long taskId);
}

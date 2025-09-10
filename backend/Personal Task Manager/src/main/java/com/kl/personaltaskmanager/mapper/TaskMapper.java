package com.kl.personaltaskmanager.mapper;

import com.kl.personaltaskmanager.model.Task;
import com.kl.personaltaskmanager.model.TaskStatus;
import com.kl.personaltaskmanager.model.dto.TaskCreateDTO;
import com.kl.personaltaskmanager.model.dto.TaskDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface TaskMapper {

    @Mapping(source = "owner.username", target = "ownerUsername")
    @Mapping(source = "status", target = "status", qualifiedByName = "statusToString")
    TaskDTO toDTO(Task task);

    @Mapping(source = "status", target = "status", qualifiedByName = "stringToStatus")
    Task toEntity(TaskCreateDTO dto);

    @Named("statusToString")
    default String statusToString(TaskStatus status) {
        return status != null ? status.name() : TaskStatus.PENDING.name();
    }

    @Named("stringToStatus")
    default TaskStatus stringToStatus(String status) {
        if (status == null || status.isBlank()) {
            return TaskStatus.PENDING; // default
        }
        try {
            return TaskStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            return TaskStatus.PENDING; // fallback if invalid
        }
    }
}

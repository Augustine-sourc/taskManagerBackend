package com.augustine.task_manager.service;

import com.augustine.task_manager.dtos.CreateTaskRequest;
import com.augustine.task_manager.dtos.TaskResponse;
import com.augustine.task_manager.dtos.UpdateTaskCompletionRequest;
import com.augustine.task_manager.dtos.UpdateTaskRequest;
import com.augustine.task_manager.entity.Task;
import com.augustine.task_manager.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class TaskService {
    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public TaskResponse createTask(CreateTaskRequest request){
        Task task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .completed(false)
                .build();

        Task savedTask = taskRepository.save(task);
        return createTaskResponse(savedTask);
    }

    public List<TaskResponse> getAllTasks(){
        return taskRepository.findAll().stream()
                .map(task -> {
                    return createTaskResponse(task);
                }).toList();
    }
    
    public TaskResponse getTaskById(Integer id){
        Task task = taskRepository.findById(id).orElseThrow(()-> new NoSuchElementException("Task does not exist"));
        return createTaskResponse(task);
    }

    public TaskResponse updateTask(Integer id, UpdateTaskRequest updateTaskRequest){
        Task task = taskRepository.findById(id).orElseThrow(()-> new NoSuchElementException("Task does not exist"));
        task.setTitle(updateTaskRequest.getTitle());
        task.setDescription(updateTaskRequest.getDescription());

        Task savedTask = taskRepository.save(task);
        return createTaskResponse(savedTask);
    }

    public TaskResponse markAsCompleted(Integer id, UpdateTaskCompletionRequest markAsComplete){
        Task task = taskRepository.findById(id).orElseThrow(()-> new NoSuchElementException("Task does not exist"));
        task.setCompleted(markAsComplete.isCompleted());

        Task savedTask = taskRepository.save(task);
        return createTaskResponse(savedTask);
    }

    public void deleteTask(Integer id){
        taskRepository.findById(id).orElseThrow(()-> new NoSuchElementException("Task does not exist"));
        taskRepository.deleteById(id);
    }

    private TaskResponse createTaskResponse(Task task){
        TaskResponse taskResponse = TaskResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .completed(task.isCompleted())
                .build();
        return  taskResponse;
    }
}

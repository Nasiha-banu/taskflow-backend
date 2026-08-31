package com.taskflow.taskflowbackend.dto;

public class DashboardResponse {

    private long totalProjects;
    private long totalTasks;
    private long todoTasks;
    private long inProgressTasks;
    private long doneTasks;

    public DashboardResponse(
            long totalProjects,
            long totalTasks,
            long todoTasks,
            long inProgressTasks,
            long doneTasks) {

        this.totalProjects = totalProjects;
        this.totalTasks = totalTasks;
        this.todoTasks = todoTasks;
        this.inProgressTasks = inProgressTasks;
        this.doneTasks = doneTasks;
    }

    public long getTotalProjects() {
        return totalProjects;
    }

    public long getTotalTasks() {
        return totalTasks;
    }

    public long getTodoTasks() {
        return todoTasks;
    }

    public long getInProgressTasks() {
        return inProgressTasks;
    }

    public long getDoneTasks() {
        return doneTasks;
    }
}
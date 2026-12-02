package uk.ac.student.tasks;

import java.net.URI;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/tasks")
@ApplicationScoped
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class TaskResource {

    private final Map<Long, Task> tasks = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong();

    public record CreateTaskRequest(String title) {
    }

    @GET
    public List<Task> listTasks() {
        return tasks.values().stream().sorted(Comparator.comparingLong(Task::id)).toList();
    }

    @GET
    @Path("/{id}")
    public Response getTask(@PathParam("id") final long id) {
        final Task task = tasks.get(id);
        if (task == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", "Task not found."))
                    .build();
        }
        return Response.ok(task).build();
    }

    @POST
    public Response createTask(final CreateTaskRequest request) {
        if (request == null || request.title() == null || request.title().isBlank()
                || request.title().strip().length() > 200) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "Title must contain between 1 and 200 characters."))
                    .build();
        }

        final long id = nextId.incrementAndGet();
        final Task task = new Task(id, request.title().strip(), false);
        tasks.put(id, task);
        return Response.created(URI.create("/tasks/" + id)).entity(task).build();
    }

    @PATCH
    @Path("/{id}/complete")
    public Response completeTask(@PathParam("id") final long id) {
        final Task task = tasks.computeIfPresent(id, (taskId, existing) ->
                new Task(existing.id(), existing.title(), true));
        if (task == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", "Task not found."))
                    .build();
        }
        return Response.ok(task).build();
    }
}
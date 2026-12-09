package org.example.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.model.User;
import org.example.service.UserService;
import java.io.IOException;
import java.util.List;

/** Apache Tomcat is a Servlet Container (also called a Web Container).
 * Think of it this way:
 * - Servlet = Java component that handles HTTP requests. A Servlet in Java is a server-side Java component that handles HTTP requests from clients (usually browsers or frontend applications) and sends HTTP responses back.
 *   In simple words: A Servlet acts as a middleman between the client and the server-side Java application. A Servlet cannot run independently like a normal Java main() application. It needs a Servlet Container, such as Apache Tomcat.
 * - Servlet Container = Environment that manages and runs Servlets.
 * - Tomcat = An implementation of a Servlet Container.
 *
 * The container is responsible for:
 * - Creating Servlet objects.
 * - Managing their lifecycle.
 * - Mapping URLs to Servlets.
 * - Receiving HTTP requests.
 * - Passing requests to the appropriate Servlet.
 * - Sending responses back to clients.
 * - Managing Servlet-related threading.
 *
 * Unlike spring boot we do not have embedded tomcat server, we have to use external tomcat server to run the application and listen to given port to listen to incoming requests.
 * Tomcat create and manage the object of the servlet UserServlet, we do not need to create and manage.
 * 1 servlet handle GET, POST, PUT, PATCH, DELETE of one request.
 *
 *
 * Now suppose you create a Spring Boot application and add this dependency:
 * <dependency>
 *     <groupId>org.springframework.boot</groupId>
 *     <artifactId>spring-boot-starter-web</artifactId>
 * </dependency>
 * What happens?
 * - Spring Boot brings the embedded Tomcat dependency by default.
 * - You write your controllers and business logic.
 * - You run your main() method.
 * - Spring Boot starts the embedded Tomcat server automatically.
 * - Your application starts accepting HTTP requests.
 *
 * Tomcat lifecycle
 * init    - (just like postconstruct)
 * service - like doPost(), doGet(), doPut(), doDelete()
 * destroy - (just like predestroy)
 *
 * Tomcat listen to port 8081
 * Tomcat receive GET /users
 * It will call mapped servlet i.e. UserServlet
 * Tomcat calls constructor of UserServlet to create the object of UserServlet and manage it just like IOC container.
 * call init of UserServlet if it is overidden in UserServlet
 * call service(HttpServletRequest request, HttpServletResponse response) UserServlet if it is overidden in UserServlet or else call service(HttpServletRequest request, HttpServletResponse response) of parent class i.e HttpServlet(There it will do if it is GET request then call doGet like that, if it is POST then call doPost)
 * doGet() of UserServlet will get called
 * once tomcat is closed, destroy method will be called.
 */
@WebServlet("/users")
public class UserServlet extends HttpServlet
{
    // we don't have dependency injection in servlet, so here we are tightly coupled as autowired is not there.
    private UserService userService = new UserService();

    public UserServlet()
    {
        System.out.println("UserServlet constructor");
    }

    @Override
    public void init()
    {
        System.out.println("init() method called after the constructor.");
    }


    // http://localhost:8081/<your-app-name>/users?id=101&name=swasthik bhat&email=swasthikbhatt18@gmail.com&mobile=8105774198
    //  http://localhost:8081/servlet-crud-app/users?id=2&name=swathi bhat&email=swathibhat@gmail.com&mobile=9591515920
    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException
    {
        String idParam = request.getParameter("id");
        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String mobile = request.getParameter("mobile");
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        if (idParam == null || idParam.isBlank() || name == null || name.isBlank() || email == null || email.isBlank() || mobile == null || mobile.isBlank())
        {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST); // 400
            response.getWriter().write("{\"message\":\"Some fields are missing.\"}");
            return;
        }

        Integer id;

        try
        {
            id = Integer.parseInt(idParam);
        }
        catch (NumberFormatException e)
        {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST); // 400
            response.getWriter().write("{\"message\":\"ID must be a valid integer.\"}");
            return;
        }

        User user = new User(id, name, email, mobile);
        User createdUser = userService.createUser(user);

        StringBuilder jsonResponse = new StringBuilder();
        jsonResponse.append("{")
                .append("\"message\":\"User created successfully.\",")
                .append("\"created user\":{")
                .append("\"id\":").append(createdUser.getId()).append(",")
                .append("\"name\":\"").append(createdUser.getName()).append("\",")
                .append("\"email\":\"").append(createdUser.getEmail()).append("\",")
                .append("\"mobile\":\"").append(createdUser.getMobile()).append("\"")
                .append("}}");

        response.setStatus(HttpServletResponse.SC_CREATED); // 201
        response.getWriter().write(jsonResponse.toString());
    }

    // http://localhost:8081/servlet-crud-app/users?id=1
    // http://localhost:8081/servlet-crud-app/users
    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException
    {
        String idParam = request.getParameter("id");
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        if(idParam == null || idParam.isBlank()) // means id is not passed in request, means client want to get all the users.
        {
            List<User> users = userService.getAllUsers();

            StringBuilder jsonResponse = new StringBuilder();
            jsonResponse.append("{\"message\":\"Users retrieved successfully.\",");
            jsonResponse.append("\"users\":[");
            for (int i = 0; i < users.size(); i++)
            {
                User user = users.get(i);
                jsonResponse.append("{")
                        .append("\"id\":").append(user.getId()).append(",")
                        .append("\"name\":\"").append(user.getName()).append("\",")
                        .append("\"email\":\"").append(user.getEmail()).append("\",")
                        .append("\"mobile\":\"").append(user.getMobile()).append("\"")
                        .append("}");

                if (i < users.size() - 1) jsonResponse.append(",");
            }
            jsonResponse.append("]}");
            response.setStatus(HttpServletResponse.SC_OK); // 200
            response.getWriter().write(jsonResponse.toString());
            return;
        }

        Integer id;
        try
        {
            id = Integer.parseInt(idParam);
        }
        catch (NumberFormatException e)
        {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST); // 400
            response.getWriter().write("{\"message\":\"Invalid user ID.\"}");
            return;
        }

        User userResponse = userService.findById(id);
        if(userResponse == null)
        {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND); // 404
            response.getWriter().write("{\"message\":\"User not found in the database.\"}");
            return;
        }
        response.setStatus(HttpServletResponse.SC_OK); // 200
        response.getWriter().write(
                "{\"message\":\"User retrieved successfully.\",\"id\":" + userResponse.getId() +
                        ",\"name\":\"" + userResponse.getName() +
                        "\",\"email\":\"" + userResponse.getEmail() +
                        "\",\"mobile\":\"" + userResponse.getMobile() + "\"}");
    }

    // http://localhost:8081/servlet-crud-app/users?id=101&name=Rahul&email=rahul@gmail.com&mobile=9876543210
    @Override
    public void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException
    {
        String idParam = request.getParameter("id");
        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String mobile = request.getParameter("mobile");

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        if (idParam == null || idParam.isBlank() || name == null || name.isBlank() || email == null || email.isBlank() || mobile == null || mobile.isBlank())
        {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST); // 400
            response.getWriter().write("{\"message\":\"Some fields are missing.\"}");
            return;
        }

        Integer id;
        try
        {
            id = Integer.parseInt(idParam);
        }
        catch (NumberFormatException e)
        {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST); // 400
            response.getWriter().write("{\"message\":\"Invalid user ID.\"}");
            return;
        }

        User updatedUser = new User(id, name, email, mobile);
        User result = userService.updateUser(id, updatedUser);

        if (result == null)
        {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            response.getWriter().write("{\"message\":\"User not found.\"}");
            return;
        }

        StringBuilder jsonResponse = new StringBuilder();

        jsonResponse.append("{")
                .append("\"message\":\"User updated successfully.\",")
                .append("\"user\":{")
                .append("\"id\":").append(result.getId()).append(",")
                .append("\"name\":\"").append(result.getName()).append("\",")
                .append("\"email\":\"").append(result.getEmail()).append("\",")
                .append("\"mobile\":\"").append(result.getMobile()).append("\"")
                .append("}}");

        response.setStatus(HttpServletResponse.SC_OK);
        response.getWriter().write(jsonResponse.toString());
    }

    // http://localhost:8081/servlet-crud-app/users?id=101
    @Override
    public void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException
    {
        String idParam = request.getParameter("id");
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        if (idParam == null || idParam.isBlank())
        {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"message\":\"User ID is required.\"}");
            return;
        }

        Integer id;

        try
        {
            id = Integer.parseInt(idParam);
        }
        catch (NumberFormatException e)
        {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"message\":\"Invalid user ID.\"}");
            return;
        }

        User deletedUser = userService.deleteUser(id);

        if (deletedUser == null)
        {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            response.getWriter().write("{\"message\":\"User not found.\"}");
            return;
        }

        StringBuilder jsonResponse = new StringBuilder();

        jsonResponse.append("{")
                .append("\"message\":\"User deleted successfully.\",")
                .append("\"deletedUser\":{")
                .append("\"id\":").append(deletedUser.getId()).append(",")
                .append("\"name\":\"").append(deletedUser.getName()).append("\",")
                .append("\"email\":\"").append(deletedUser.getEmail()).append("\",")
                .append("\"mobile\":\"").append(deletedUser.getMobile()).append("\"")
                .append("}}");

        response.setStatus(HttpServletResponse.SC_OK);
        response.getWriter().write(jsonResponse.toString());
    }

    // To destroy tomcat, open another terminal in tomcat folder
    // Execute ./bin/shutdown.sh
    @Override
    public void destroy()
    {
        System.out.println("destroy() method called.");
    }
}
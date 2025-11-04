package app.security.controllers;

import app.exceptions.ApiException;
import app.security.daos.UserDAO;
import app.security.entities.User;
import app.utils.Utils;
import dk.bugelhartmann.TokenSecurity;
import dk.bugelhartmann.UserDTO;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import org.mindrot.jbcrypt.BCrypt;

import java.util.Map;
import java.util.Set;

public class AuthController {

    private final UserDAO userDAO = new UserDAO();
    private final TokenSecurity tokenSecurity = new TokenSecurity(); // ✅ fixed constructor

    /**
     * Registers a new user.
     */
    public void register(Context ctx) {
        Map<String, String> json = ctx.bodyAsClass(Map.class);
        String username = json.get("username");
        String password = json.get("password");

        if (username == null || password == null) {
            throw new ApiException(400, "Username and password are required");
        }

        if (userDAO.getUserByUsername(username) != null) {
            throw new ApiException(400, "Username already exists");
        }

        String hashed = BCrypt.hashpw(password, BCrypt.gensalt());
        User user = new User(username, hashed);
        userDAO.create(user);

        ctx.status(HttpStatus.CREATED).json(Map.of("message", "User created successfully"));
    }

    /**
     * Logs in an existing user and returns a JWT token.
     */
    public void login(Context ctx) {
        Map<String, String> json = ctx.bodyAsClass(Map.class);
        String username = json.get("username");
        String password = json.get("password");

        if (username == null || password == null) {
            throw new ApiException(400, "Username and password are required");
        }

        User user = userDAO.getUserByUsername(username);
        if (user == null || !BCrypt.checkpw(password, user.getPassword())) {
            throw new ApiException(401, "Invalid credentials");
        }

        Set<String> roles = user.getRolesAsStrings();

        String ISSUER = System.getenv("ISSUER") != null
                ? System.getenv("ISSUER")
                : Utils.getPropertyValue("ISSUER", "config.properties");
        String EXPIRE = System.getenv("TOKEN_EXPIRE_TIME") != null
                ? System.getenv("TOKEN_EXPIRE_TIME")
                : Utils.getPropertyValue("TOKEN_EXPIRE_TIME", "config.properties");
        String SECRET = System.getenv("SECRET_KEY") != null
                ? System.getenv("SECRET_KEY")
                : Utils.getPropertyValue("SECRET_KEY", "config.properties");

        try {
            String token = tokenSecurity.createToken(
                    new UserDTO(username, roles),
                    ISSUER,
                    EXPIRE,
                    SECRET
            );

            ctx.status(HttpStatus.OK).json(Map.of(
                    "username", username,
                    "token", token
            ));

        } catch (dk.bugelhartmann.TokenCreationException e) {
            // ✅ Handle TokenSecurity failure gracefully
            throw new ApiException(500, "Token creation failed: " + e.getMessage());
        }
    }
}


package app.security.daos;

import dk.bugelhartmann.UserDTO;
import io.javalin.validation.ValidationException;
import app.security.entities.User;

public interface ISecurityDAO {
    UserDTO getVerifiedUser(String username, String password) throws ValidationException;
    User createUser(String username, String password);
    User addRole(UserDTO user, String newRole);
}

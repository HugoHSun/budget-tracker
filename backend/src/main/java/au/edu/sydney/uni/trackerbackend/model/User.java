package au.edu.sydney.uni.trackerbackend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "app_users")
@Getter @Setter @NoArgsConstructor
public class User extends BaseModel {

    @Email
    @Column(nullable = false, unique = true, length = 128)
    private String email;

    @Column(nullable = false, length = 60)
    private String firstName;

    @Column(nullable = false, length = 60)
    private String lastName;

    /** ISO-4217 currency code like "AUD", "USD" */
    @Column(nullable = false, length = 3)
    private String currencyCode = "AUD";

    /**
     * Store only a salted/hashed password (e.g., bcrypt/argon2).
     * Length 60 fits bcrypt; use longer if Argon2 encoder in your stack yields more.
     */
    @Column(nullable = false, length = 100)
    private String passwordHash;

    public User(String email, String firstName, String lastName, String currencyCode, String passwordHash) {
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.currencyCode = currencyCode;
        this.passwordHash = passwordHash;
    }
}

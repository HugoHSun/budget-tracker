package au.edu.sydney.uni.trackerbackend.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "users") // avoid reserved word "user"
@Data                   // generates getters, setters, toString, equals, hashCode
@NoArgsConstructor      // required by Hibernate
@AllArgsConstructor
@Builder                // optional: nice for creating instances
public class UserModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String username;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(nullable = false)
    private String password;
}

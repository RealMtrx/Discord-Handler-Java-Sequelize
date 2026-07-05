import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {
    @Id
    @Column(name = "id", length = 32)
    public String id;

    @Column(name = "created_at")
    public long createdAt;

    public User() {}

    public User(String id) {
        this.id = id;
        this.createdAt = System.currentTimeMillis();
    }
}

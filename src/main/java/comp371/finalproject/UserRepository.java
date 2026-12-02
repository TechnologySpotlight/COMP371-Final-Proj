package comp371.finalproject;

public interface UserRepository extends Repository<User, String> {
    long count();
}

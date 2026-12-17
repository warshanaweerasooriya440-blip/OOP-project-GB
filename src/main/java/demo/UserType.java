package demo;
public abstract class UserType {
    private final String id, email, passwordHash, salt;
    protected UserType(String id, String email, String passwordHash, String salt) {
        this.id=id; this.email=email; this.passwordHash=passwordHash; this.salt=salt;
    }
    public String getId(){return id;}
    public String getEmail(){return email;}
    public String getPasswordHash(){return passwordHash;}
    public String getSalt(){return salt;}
}

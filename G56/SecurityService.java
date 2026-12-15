package group56;
import demo.*;
import java.util.*;
import java.security.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
public class SecurityService {
    private final Map<String,UserType> users = new HashMap<>();
    public SecurityService(Collection<UserType> users){for(UserType u:users)this.users.put(u.getEmail(),u);}
    public static String generateSalt(){byte[] b=new byte[16];new SecureRandom().nextBytes(b);return Base64.getEncoder().encodeToString(b);}
    public static String hashPassword(String password,String salt){
        PBEKeySpec spec=new PBEKeySpec(password.toCharArray(),Base64.getDecoder().decode(salt),600000,256);
        try{return Base64.getEncoder().encodeToString(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded());}
        catch(GeneralSecurityException e){throw new IllegalStateException(e);}finally{spec.clearPassword();}
    }
    public UserType authenticate(String email,String password){
        UserType u=users.get(email);
        if(u==null || !MessageDigest.isEqual(Base64.getDecoder().decode(u.getPasswordHash()),Base64.getDecoder().decode(hashPassword(password,u.getSalt())))) throw new SecurityException("Invalid credentials");
        return u;
    }
    public boolean hasPermission(UserType user,String action){
        if(user==null || users.get(user.getEmail())!=user)return false;
        return switch(action){case "SUBMIT" -> user instanceof Admin;case "APPROVE","REJECT" -> user instanceof Dean;default -> false;};
    }
}

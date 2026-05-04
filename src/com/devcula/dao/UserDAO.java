package com.devcula.dao;
import com.devcula.bean.ChangePassword;
import com.devcula.bean.Login;
import com.devcula.bean.User;
import com.devcula.entity.UserEntity;
import com.devcula.resources.JsonStore;
import com.devcula.validator.Validator;
import com.google.gson.reflect.TypeToken;
import java.util.Calendar;
import java.util.List;
public class UserDAO {
    private List<UserEntity> loadUsers() {
        return JsonStore.readAll(JsonStore.USERS, new TypeToken<List<UserEntity>>(){}.getType());
    }
    private void saveUsers(List<UserEntity> users) throws Exception {
        JsonStore.writeAll(JsonStore.USERS, users);
    }
    private UserEntity findByEmail(List<UserEntity> users, String emailId) {
        for (UserEntity ue : users) { if (emailId.equalsIgnoreCase(ue.getEmailId())) return ue; }
        return null;
    }
    public User findEmailId(String emailId) throws Exception {
        UserEntity ue = findByEmail(loadUsers(), emailId);
        if (ue == null) return null;
        User user = new User();
        user.setAnswer(ue.getAnswer());
        String q = ue.getQuestion();
        // Support both stored question text and legacy numeric codes
        if (q != null && q.matches("\\d+")) {
            switch (q) {
                case "1": q = "What is your first pet's name?"; break;
                case "2": q = "In what year was your mother born?"; break;
                case "3": q = "What primary school did you attend?"; break;
                default: break;
            }
        }
        user.setQuestion(q);
        return user;
    }
    public String registerUser(User user) throws Exception {
        List<UserEntity> users = loadUsers();
        if (findByEmail(users, user.getEmailId()) != null)
            throw new Exception("DAO.TECHNICAL_ERROR");
        UserEntity ue = new UserEntity();
        ue.setContactNo(user.getContactNo()); ue.setDateOfBirth(user.getDateOfBirth());
        ue.setEmailId(user.getEmailId().toLowerCase()); ue.setFirstName(user.getFirstName());
        ue.setGender(user.getGender()); ue.setLastName(user.getLastName());
        ue.setPassword(user.getPassword()); ue.setQuestion(user.getQuestion());
        ue.setAnswer(user.getAnswer());
        users.add(ue);
        saveUsers(users);
        return "You have registered successfully. Kindly login to continue";
    }
    public Login login(Login loginBean) throws Exception {
        UserEntity ue = findByEmail(loadUsers(), loginBean.getEmailId());
        if (ue == null) throw new Exception("Login.INVALID_EMAIL");
        if (!ue.getPassword().equals(loginBean.getPassword())) throw new Exception("Login.INVALID_PASSWORD");
        loginBean.setName(ue.getFirstName());
        loginBean.setHash(new Validator().generateHash(ue.getEmailId() + ue.getPassword()));
        return loginBean;
    }
    public User getUser(User user) throws Exception {
        UserEntity ue = findByEmail(loadUsers(), user.getEmailId());
        if (ue == null) throw new Exception("Login.USER_NOT_FOUND");
        user.setContactNo(ue.getContactNo()); user.setDateOfBirth(ue.getDateOfBirth());
        user.setFirstName(ue.getFirstName()); user.setGender(ue.getGender());
        user.setLastName(ue.getLastName());
        return user;
    }
    public String changePassword(ChangePassword bean) throws Exception {
        List<UserEntity> users = loadUsers();
        UserEntity ue = findByEmail(users, bean.getEmailId());
        if (ue == null) throw new Exception("Login.USER_NOT_FOUND");
        if (!bean.getOldPassword().equals(ue.getPassword())) throw new Exception("Invalid.OLD_PASSWORD");
        ue.setPassword(bean.getNewPassword());
        saveUsers(users);
        return "Password changed successfully.";
    }
    public String updateProfile(User user) throws Exception {
        List<UserEntity> users = loadUsers();
        UserEntity ue = findByEmail(users, user.getEmailId());
        if (ue == null) throw new Exception("Login.USER_NOT_FOUND");
        if (!ue.getPassword().equals(user.getPassword())) throw new Exception("Login.INVALID_PASSWORD");
        ue.setFirstName(user.getFirstName()); ue.setLastName(user.getLastName());
        ue.setContactNo(user.getContactNo());
        saveUsers(users);
        return "Profile Updated Successfully";
    }
    public String setNewPassword(Login login) throws Exception {
        List<UserEntity> users = loadUsers();
        UserEntity ue = findByEmail(users, login.getEmailId());
        if (ue == null) throw new Exception("Login.USER_NOT_FOUND");
        ue.setPassword(login.getPassword());
        saveUsers(users);
        return "Password reset successfully.";
    }
    public Login authenticateUser(Login login) throws Exception {
        UserEntity ue = findByEmail(loadUsers(), login.getEmailId());
        if (ue != null) {
            String value = login.getEmailId() + ue.getPassword();
            Validator validator = new Validator();
            if (login.getHash().equals(validator.generateHash(value))) {
                login.setMessage(validator.generateHash(value));
                login.setName(ue.getFirstName());
            }
        }
        return login;
    }
    public void resetPassword(User user) throws Exception {
        List<UserEntity> users = loadUsers();
        UserEntity ue = findByEmail(users, user.getEmailId());
        if (ue == null) throw new Exception("Login.INVALID_EMAIL");
        if (!ue.getAnswer().equals(user.getAnswer())) throw new Exception("Login.SMART");
        ue.setPassword(new Validator().generateHash(user.getPassword()));
        saveUsers(users);
    }
}

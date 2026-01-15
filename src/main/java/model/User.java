package model;

public class User {
    private String userId;
    private String password;
    private String name;
    private String email;
    private String profileImage = "/img/default-profile.png";

    public User(String userId, String password, String name, String email, String profileImage) {
        this.userId = userId;
        this.password = password;
        this.name = name;
        this.email = email;
        if (profileImage != null && !profileImage.isBlank()) {
            this.profileImage = profileImage;
        }
    }

    public String getUserId() {
        return userId;
    }

    public String getPassword() {
        return password;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getProfileImage() {
        return profileImage;
    }

    @Override
    public String toString() {
        return "User [userId=" + userId + ", password=" + password + ", name=" + name + ", email=" + email + "]";
    }
}

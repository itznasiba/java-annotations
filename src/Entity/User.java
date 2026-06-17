package Entity;

import annotations.InputChecker;

public class User {

    @InputChecker
    public String email;

    public User(String email){
        this.email=email;
    }
    public String getEmail(){
        return email;
    }

    public User(){};
}

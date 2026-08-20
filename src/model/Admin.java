package model;

public class Admin extends User {

    public Admin(String name, String email) {
        super(name, email);
    }

    public void setName(String newName){
        this.name = newName;
    }

    public String getName(){
        return this.name;
    }

    public void setEmail(String newEmail){
        this.email = newEmail;
    }

    public String getEmail(){
        return this.email;
    }
}
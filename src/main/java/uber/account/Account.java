package uber.account;

import uber.Validate;

/** Datos que comparten quien viaja y quien conduce. */
public abstract class Account {

    private final String name;
    private final String email;

    protected Account(String name, String email) {
        this.name = Validate.text(name, "el nombre");
        this.email = Validate.email(email);
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public String toString() {
        return name;
    }
}

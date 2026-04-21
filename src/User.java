import java.util.UUID;

public abstract class User {
    // Fields or Information
    protected String userId;
    protected String lastName;
    protected String middleName;
    protected String firstName;
    protected String address;
    protected String contactNumber;
    protected String emailAddress;
    protected String role;

    // 1. ORIGINAL CONSTRUCTOR (For Registration)
    public User(
            String _lastName,
            String _middleName,
            String _firstName,
            String _address,
            String _contactNumber,
            String _emailAddress,
            String _role
    ) {
        this.userId = UUID.randomUUID().toString();
        this.lastName = _lastName;
        this.middleName = _middleName;
        this.firstName = _firstName;
        this.address = _address;
        this.contactNumber = _contactNumber;
        this.emailAddress = _emailAddress;
        this.role = _role;
    }

    // 2. NEW CONSTRUCTOR (For Sign-In - skips UUID generation)
    public User(
            String _userId,
            String _lastName,
            String _middleName,
            String _firstName,
            String _address,
            String _contactNumber,
            String _emailAddress,
            String _role
    ) {
        this.userId = _userId;
        this.lastName = _lastName;
        this.middleName = _middleName;
        this.firstName = _firstName;
        this.address = _address;
        this.contactNumber = _contactNumber;
        this.emailAddress = _emailAddress;
        this.role = _role;
    }

    public abstract void run();
}
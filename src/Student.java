public class Student {
    private int studentId;
    private String name;
    private String hostel;
    private String contact;

    public Student(String name, String hostel, String contact) {
        this.name = name;
        this.hostel = hostel;
        this.contact = contact;
    }

    public Student(int studentId, String name, String hostel, String contact) {
        this.studentId = studentId;
        this.name = name;
        this.hostel = hostel;
        this.contact = contact;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getName() {
        return name;
    }

    public String getHostel() {
        return hostel;
    }

    public String getContact() {
        return contact;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setHostel(String hostel) {
        this.hostel = hostel;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }
}


package J08_ObjectOrientedProgramming.L12_NestedClasses;

/*
 Member Inner Class

 Why am I learning this?
 Sometimes one class is closely related to another class
 and does not make much sense independently.

 A member inner class allows me to define a class directly
 inside another class, outside its methods.

 Here, Address belongs to Student.
 Every Student object can have its own Address object.

 Therefore, Address is defined as a member inner class.
 */

public class C02_MemberInnerClass {

    public static void main(String[] args) {

        Student student = new Student("Vivek", 101);

        /*
         A member inner class object is created through
         an existing object of the outer class.

         Syntax:
         OuterClass.InnerClass object = outerObject.new InnerClass();
         */

        Student.Address address = student.new Address("Koderma", "Jharkhand");

        student.showStudent();

        address.showAddress();
        address.showCompleteDetails();
    }
}


/*
 Student represents a student and stores their personal details.

 Address is declared directly inside Student,
 but outside its methods.

 Therefore, Address is a member inner class.
 */
class Student {

    private String name;
    private int rollNumber;

    Student(String name, int rollNumber) {
        this.name = name;
        this.rollNumber = rollNumber;
    }

    void showStudent() {

        System.out.println("Student: " + name);
        System.out.println("Roll Number: " + rollNumber);
    }


    /*
     Address is a member inner class.

     Why make it an inner class?

     An address is closely related to a particular student.
     It belongs to that student's details.

     A member inner class can directly access all members
     of its enclosing class, including private members.

     Here, Address can directly access:
     - name
     - rollNumber

     because its object is associated with a particular
     Student object.
     */
    class Address {

        private String city;
        private String state;

        Address(String city, String state) {
            this.city = city;
            this.state = state;
        }

        /*
         This method displays only the address details.

         These variables belong to the Address inner class.
         */
        void showAddress() {

            System.out.println("City: " + city);
            System.out.println("State: " + state);
        }

        /*
         This method displays both Student and Address details.

         Notice that we can directly access:

         Outer class members:
         - name
         - rollNumber

         Inner class members:
         - city
         - state

         No Student object reference is required inside
         the inner class to access the outer class members.
         */
        void showCompleteDetails() {

            System.out.println("\n----- Complete Details -----");

            // Direct access to the outer Student object's fields.
            System.out.println("Student: " + name);
            System.out.println("Roll Number: " + rollNumber);

            // Access to Address's own fields.
            System.out.println("City: " + city);
            System.out.println("State: " + state);

            System.out.println("----------------------------");
        }
    }
}

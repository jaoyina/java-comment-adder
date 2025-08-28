public class SimpleTest {
    public void outerMethod() {
        System.out.println("Outer method");
    }
    
    class Inner {
        public void innerMethod() {
            System.out.println("Inner method");
        }
    }
}
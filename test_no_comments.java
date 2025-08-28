public class TestNoComments {
    
    public void outerMethod() {
        System.out.println("Outer method");
    }
    
    public class InnerClass {
        public void innerMethod() {
            System.out.println("Inner method");
        }
        
        public class DeepInnerClass {
            public void deepInnerMethod() {
                System.out.println("Deep inner method");
            }
        }
    }
    
    public static class StaticInnerClass {
        public void staticInnerMethod() {
            System.out.println("Static inner method");
        }
    }
}
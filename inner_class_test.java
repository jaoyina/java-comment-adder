public class OuterClass {
    public void outerPublicMethod() {
        System.out.println("This is a public method in the outer class");
    }
    
    protected void outerProtectedMethod() {
        System.out.println("This is a protected method in the outer class");
        
        // Inner class with public methods
        class LocalInnerClass {
            public void innerPublicMethod() {
                System.out.println("This is a public method in a local inner class");
            }
        }
    }
    
    public class InnerClass {
        public void innerPublicMethod() {
            System.out.println("This is a public method in an inner class");
        }
        
        protected void innerProtectedMethod() {
            System.out.println("This is a protected method in an inner class");
        }
    }
    
    public static class StaticInnerClass {
        public void staticInnerPublicMethod() {
            System.out.println("This is a public method in a static inner class");
        }
    }
}
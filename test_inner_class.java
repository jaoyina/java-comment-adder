public class TestInnerClass {
    
    /**
     * 主类的公共方法
     */
    public void outerMethod() {
        System.out.println("Outer method");
    }
    
    public class InnerClass {
        /**
         * 内部类的公共方法
         */
        public void innerMethod() {
            System.out.println("Inner method");
        }
        
        public class DeepInnerClass {
            /**
             * 深层内部类的公共方法
             */
            public void deepInnerMethod() {
                System.out.println("Deep inner method");
            }
        }
    }
    
    public static class StaticInnerClass {
        /**
         * 静态内部类的公共方法
         */
        public void staticInnerMethod() {
            System.out.println("Static inner method");
        }
    }
}
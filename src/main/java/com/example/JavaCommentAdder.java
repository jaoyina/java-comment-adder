package com.example;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseResult;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.comments.Comment;
import com.github.javaparser.printer.lexicalpreservation.LexicalPreservingPrinter;
import org.apache.commons.lang3.StringUtils;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.HashSet;

public class JavaCommentAdder {

    private static final String OUTPUT_DIR_NAME = "modified_sources";
    private static Set<String> excludedAuthors = new HashSet<>();

    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("Usage: java JavaCommentAdder <source_directory> [excluded_author1,excluded_author2,...]");
            System.exit(1);
        }

        String sourceDirPath = args[0];
        File sourceDir = new File(sourceDirPath);

        if (!sourceDir.exists() || !sourceDir.isDirectory()) {
            System.err.println("The provided path is not a valid directory: " + sourceDirPath);
            System.exit(1);
        }

        // Clean the output directory
        cleanOutputDirectory();

        // Parse excluded authors if provided
        if (args.length > 1) {
            String[] authors = args[1].split(",");
            for (String author : authors) {
                excludedAuthors.add(author.trim());
            }
            System.out.println("Excluding commits by authors: " + String.join(", ", excludedAuthors));
        }

        try {
            processJavaFiles(sourceDirPath);
        } catch (IOException e) {
            System.err.println("An error occurred while processing files: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void cleanOutputDirectory() {
        Path outputDir = Paths.get(OUTPUT_DIR_NAME);
        if (Files.exists(outputDir)) {
            try {
                Files.walkFileTree(outputDir, new SimpleFileVisitor<Path>() {
                    @Override
                    public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                        Files.delete(file);
                        return FileVisitResult.CONTINUE;
                    }

                    @Override
                    public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
                        Files.delete(dir);
                        return FileVisitResult.CONTINUE;
                    }
                });
                System.out.println("Cleaned output directory: " + OUTPUT_DIR_NAME);
            } catch (IOException e) {
                System.err.println("Warning: Could not clean output directory: " + e.getMessage());
            }
        }
    }

    private static void processJavaFiles(String sourceDirPath) throws IOException {
        Path startPath = Paths.get(sourceDirPath);
        List<Path> javaFiles = new ArrayList<>();
        
        // Collect all Java files first to know the total count for progress tracking
        Files.walkFileTree(startPath, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                if (file.toString().endsWith(".java")) {
                    javaFiles.add(file);
                }
                return FileVisitResult.CONTINUE;
            }
        });

        int totalFiles = javaFiles.size();
        if (totalFiles == 0) {
            System.out.println("No Java files found in the directory: " + sourceDirPath);
            return;
        }

        System.out.println("Found " + totalFiles + " Java files. Starting processing...");

        for (int i = 0; i < totalFiles; i++) {
            Path javaFile = javaFiles.get(i);
            // Check if the file's last commit author is in the excluded list
            if (isAuthorExcluded(javaFile)) {
                System.out.printf("\rSkipping file %d of %d (excluded author): %s", (i + 1), totalFiles, javaFile.toString());
                continue;
            }
            
            processSingleJavaFile(javaFile, startPath);
            // Print progress
            System.out.printf("\rProcessing file %d of %d: %s", (i + 1), totalFiles, javaFile.toString());
        }
        System.out.println("\nProcessing completed.");
    }

    private static boolean isAuthorExcluded(Path javaFile) {
        if (excludedAuthors.isEmpty()) {
            return false; // No authors to exclude
        }
        
        try {
            // Execute git command to get the last commit author for the file
            ProcessBuilder processBuilder = new ProcessBuilder("git", "log", "-1", "--pretty=format:%an", javaFile.toString());
            processBuilder.directory(javaFile.getParent().toFile()); // Set working directory to file's directory
            Process process = processBuilder.start();
            
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String author = reader.readLine();
            
            int exitCode = process.waitFor();
            if (exitCode == 0 && author != null) {
                boolean excluded = excludedAuthors.contains(author.trim());
                if (excluded) {
                    System.out.println("\nDebug: Excluding file " + javaFile.toString() + " committed by " + author.trim());
                }
                return excluded;
            } else {
                System.out.println("\nDebug: Could not determine author for file " + javaFile.toString() + ", exit code: " + exitCode);
            }
        } catch (Exception e) {
            // If git command fails, we'll process the file as usual
            System.err.println("\nWarning: Could not determine author for file " + javaFile.toString() + ". Processing anyway.");
            e.printStackTrace();
        }
        
        return false; // Default to not exclude if we can't determine the author
    }

    private static void processSingleJavaFile(Path javaFile, Path sourceRootPath) {
        try {
            // Parse the file with LexicalPreservingPrinter to keep formatting
            CompilationUnit cu = StaticJavaParser.parse(javaFile);
            LexicalPreservingPrinter.setup(cu);

            boolean modified = false;
            
            // Find all public methods
            List<MethodDeclaration> methods = cu.findAll(MethodDeclaration.class);
            for (MethodDeclaration method : methods) {
                // Check if the method is in an inner class or anonymous class
                boolean isInInnerClass = false;
                com.github.javaparser.ast.Node parent = method.getParentNode().orElse(null);
                while (parent != null) {
                    if (parent instanceof com.github.javaparser.ast.body.ClassOrInterfaceDeclaration) {
                        com.github.javaparser.ast.body.ClassOrInterfaceDeclaration classDecl = 
                            (com.github.javaparser.ast.body.ClassOrInterfaceDeclaration) parent;
                        // If this class is not the main class (the first class in the file), it's an inner class
                        if (classDecl.getParentNode().filter(p -> p instanceof com.github.javaparser.ast.body.ClassOrInterfaceDeclaration).isPresent()) {
                            isInInnerClass = true;
                            break;
                        }
                    } else if (parent instanceof com.github.javaparser.ast.body.EnumDeclaration) {
                        // Enums can also contain methods that we want to skip
                        isInInnerClass = true;
                        break;
                    } else if (parent instanceof com.github.javaparser.ast.expr.ObjectCreationExpr) {
                        // Anonymous classes created with 'new Interface() { ... }'
                        isInInnerClass = true;
                        break;
                    }
                    parent = parent.getParentNode().orElse(null);
                }
                
                // Skip methods in inner classes
                if (isInInnerClass) continue;
                
                if (method.isPublic()) {
                    // Check if it already has a comment
                    Comment comment = method.getComment().orElse(null);
                    if (comment == null || StringUtils.isBlank(comment.getContent())) {
                        // Generate and add comment
                        String methodComment = generateMethodComment(method);
                        method.setComment(new com.github.javaparser.ast.comments.JavadocComment(methodComment));
                        modified = true;
                    }
                }
            }

            // If any method was modified, write the file to the output directory
            if (modified) {
                // Determine the relative path of the file within the source directory
                Path relativePath = sourceRootPath.relativize(javaFile);
                // Create the output file path
                Path outputFile = Paths.get(OUTPUT_DIR_NAME).resolve(relativePath);
                
                // Ensure the output directory structure exists
                Files.createDirectories(outputFile.getParent());
                
                // Write the modified file
                try (Writer writer = Files.newBufferedWriter(outputFile, StandardCharsets.UTF_8)) {
                    writer.write(LexicalPreservingPrinter.print(cu));
                }
            }
        } catch (Exception e) {
            System.err.println("\nError processing file " + javaFile.toString() + ": " + e.getMessage());
        }
    }

    private static String generateMethodComment(MethodDeclaration method) {
        StringBuilder commentBuilder = new StringBuilder();
        
        // Add method description based on method name and parameters
        String methodName = method.getNameAsString();
        String methodDescription = generateMethodDescription(methodName, method.getParameters());
        commentBuilder.append("* ").append(methodDescription).append("\n");
        
        // Add parameter descriptions
        method.getParameters().forEach(param -> {
            String paramDescription = generateParameterDescription(param.getNameAsString(), param.getType().asString());
            commentBuilder.append(" * @param ")
                          .append(param.getNameAsString())
                          .append(" ")
                          .append(paramDescription)
                          .append("\n");
        });
        
        // Add return description if not void
        if (!method.getType().asString().equals("void")) {
            String returnDescription = generateReturnDescription(method.getType().asString());
            commentBuilder.append(" * @return ")
                          .append(returnDescription)
                          .append("\n");
        }
        
        // Add throws descriptions (simplified)
        method.getThrownExceptions().forEach(exception -> {
            String exceptionDescription = generateExceptionDescription(exception.toString());
            commentBuilder.append(" * @throws ")
                          .append(exception.toString())
                          .append(" ")
                          .append(exceptionDescription)
                          .append("\n");
        });
        
        commentBuilder.append(" ");
        return commentBuilder.toString();
    }
    
    /**
     * Generates a method description based on the method name and parameters.
     * This is a simplified implementation that could be enhanced with more
     * sophisticated analysis of the method's AST.
     */
    private static String generateMethodDescription(String methodName, List<com.github.javaparser.ast.body.Parameter> parameters) {
        StringBuilder description = new StringBuilder();
        
        // Try to infer the method's purpose from its name
        if (methodName.startsWith("get") && parameters.isEmpty()) {
            description.append("获取").append(methodName.substring(3)).append("的值");
        } else if (methodName.startsWith("set") && parameters.size() == 1) {
            description.append("设置").append(methodName.substring(3)).append("的值");
        } else if (methodName.startsWith("is") && parameters.isEmpty()) {
            description.append("判断").append(methodName.substring(2)).append("是否为真");
        } else if (methodName.startsWith("add") && parameters.size() >= 1) {
            description.append("添加").append(methodName.substring(3));
        } else if (methodName.startsWith("remove") && parameters.size() >= 1) {
            description.append("移除").append(methodName.substring(6));
        } else if (methodName.startsWith("create") && parameters.isEmpty()) {
            description.append("创建").append(methodName.substring(6));
        } else if (methodName.startsWith("delete") || methodName.startsWith("destroy")) {
            description.append("删除相关资源");
        } else if (methodName.startsWith("init") || methodName.startsWith("initialize")) {
            description.append("初始化相关资源");
        } else if (methodName.startsWith("validate")) {
            description.append("验证参数或状态的有效性");
        } else if (methodName.startsWith("process") || methodName.startsWith("handle")) {
            description.append("处理相关业务逻辑");
        } else if (methodName.startsWith("find") || methodName.startsWith("search") || methodName.startsWith("query")) {
            description.append("查找或查询相关数据");
        } else if (methodName.startsWith("save") || methodName.startsWith("store")) {
            description.append("保存或存储数据");
        } else if (methodName.startsWith("load")) {
            description.append("加载相关数据");
        } else if (methodName.startsWith("convert") || methodName.startsWith("transform")) {
            description.append("转换数据格式或类型");
        } else if (methodName.startsWith("calculate") || methodName.startsWith("compute")) {
            description.append("计算或运算相关数据");
        } else if (methodName.startsWith("send") || methodName.startsWith("transmit")) {
            description.append("发送数据或消息");
        } else if (methodName.startsWith("receive")) {
            description.append("接收数据或消息");
        } else if (methodName.startsWith("open") || methodName.startsWith("start")) {
            description.append("打开或启动相关资源");
        } else if (methodName.startsWith("close") || methodName.startsWith("stop")) {
            description.append("关闭或停止相关资源");
        } else if (methodName.startsWith("reset")) {
            description.append("重置相关状态或数据");
        } else if (methodName.startsWith("update")) {
            description.append("更新相关数据");
        } else if (methodName.startsWith("compare")) {
            description.append("比较两个对象或值");
        } else if (methodName.startsWith("sort")) {
            description.append("对数据进行排序");
        } else if (methodName.startsWith("filter")) {
            description.append("过滤数据集合");
        } else {
            // Default description
            description.append("执行").append(methodName).append("操作");
        }
        
        return description.toString();
    }
    
    /**
     * Generates a parameter description based on the parameter name and type.
     * This is a simplified implementation that could be enhanced with more
     * sophisticated analysis.
     */
    private static String generateParameterDescription(String paramName, String paramType) {
        // Try to infer the parameter's purpose from its name and type
        if (paramName.contains("id") || paramName.contains("Id") || paramName.contains("ID")) {
            if (paramType.equals("String")) {
                return "唯一标识符字符串";
            } else if (paramType.equals("long") || paramType.equals("Long") || 
                       paramType.equals("int") || paramType.equals("Integer")) {
                return "唯一标识符";
            }
        } else if (paramName.contains("name") || paramName.contains("Name")) {
            return "名称";
        } else if (paramName.contains("count") || paramName.contains("Count")) {
            return "数量";
        } else if (paramName.contains("size") || paramName.contains("Size")) {
            return "大小";
        } else if (paramName.contains("index") || paramName.contains("Index")) {
            return "索引";
        } else if (paramName.contains("flag") || paramName.contains("Flag")) {
            return "标志位";
        } else if (paramName.contains("data") || paramName.contains("Data")) {
            return "数据内容";
        } else if (paramName.contains("config") || paramName.contains("Config")) {
            return "配置信息";
        } else if (paramName.contains("context") || paramName.contains("Context")) {
            return "上下文信息";
        } else if (paramName.contains("request") || paramName.contains("Request")) {
            return "请求对象";
        } else if (paramName.contains("response") || paramName.contains("Response")) {
            return "响应对象";
        } else if (paramName.contains("result") || paramName.contains("Result")) {
            return "结果对象";
        } else if (paramName.contains("list") || paramName.contains("List")) {
            return "列表数据";
        } else if (paramName.contains("map") || paramName.contains("Map")) {
            return "映射数据";
        } else if (paramName.contains("set") || paramName.contains("Set")) {
            return "集合数据";
        } else if (paramName.contains("array") || paramName.contains("Array")) {
            return "数组数据";
        } else if (paramName.contains("file") || paramName.contains("File")) {
            return "文件对象";
        } else if (paramName.contains("path") || paramName.contains("Path")) {
            return "路径信息";
        } else if (paramName.contains("url") || paramName.contains("Url") || paramName.contains("URL")) {
            return "URL地址";
        } else if (paramName.contains("date") || paramName.contains("Date")) {
            return "日期时间";
        } else if (paramName.contains("time") || paramName.contains("Time")) {
            return "时间戳";
        } else if (paramName.contains("exception") || paramName.contains("Exception")) {
            return "异常对象";
        } else if (paramName.contains("callback") || paramName.contains("Callback")) {
            return "回调函数";
        } else if (paramName.contains("listener") || paramName.contains("Listener")) {
            return "监听器";
        } else if (paramName.contains("factory") || paramName.contains("Factory")) {
            return "工厂对象";
        } else if (paramName.contains("builder") || paramName.contains("Builder")) {
            return "构建器";
        } else if (paramName.contains("validator") || paramName.contains("Validator")) {
            return "验证器";
        } else if (paramName.contains("manager") || paramName.contains("Manager")) {
            return "管理器";
        } else if (paramName.contains("service") || paramName.contains("Service")) {
            return "服务对象";
        } else if (paramName.contains("dao") || paramName.contains("Dao") || paramName.contains("DAO")) {
            return "数据访问对象";
        } else if (paramName.contains("repo") || paramName.contains("Repo") || paramName.contains("Repository")) {
            return "仓库对象";
        } else if (paramName.contains("entity") || paramName.contains("Entity")) {
            return "实体对象";
        } else if (paramName.contains("dto") || paramName.contains("Dto") || paramName.contains("DTO")) {
            return "数据传输对象";
        } else if (paramName.contains("vo") || paramName.contains("Vo") || paramName.contains("VO")) {
            return "视图对象";
        } else if (paramName.contains("pojo") || paramName.contains("Pojo") || paramName.contains("POJO")) {
            return "简单Java对象";
        } else if (paramName.contains("json") || paramName.contains("Json") || paramName.contains("JSON")) {
            return "JSON数据";
        } else if (paramName.contains("xml") || paramName.contains("Xml") || paramName.contains("XML")) {
            return "XML数据";
        } else if (paramName.contains("sql") || paramName.contains("Sql") || paramName.contains("SQL")) {
            return "SQL语句";
        } else if (paramName.contains("query") || paramName.contains("Query")) {
            return "查询语句";
        } else if (paramName.contains("condition") || paramName.contains("Condition")) {
            return "条件参数";
        } else if (paramName.contains("filter") || paramName.contains("Filter")) {
            return "过滤条件";
        } else if (paramName.contains("sort") || paramName.contains("Sort")) {
            return "排序参数";
        } else if (paramName.contains("page") || paramName.contains("Page")) {
            return "分页参数";
        } else if (paramName.contains("limit") || paramName.contains("Limit")) {
            return "限制数量";
        } else if (paramName.contains("offset") || paramName.contains("Offset")) {
            return "偏移量";
        } else if (paramName.contains("order") || paramName.contains("Order")) {
            return "排序方式";
        } else if (paramName.contains("type") || paramName.contains("Type")) {
            return "类型";
        } else if (paramName.contains("status") || paramName.contains("Status")) {
            return "状态";
        } else if (paramName.contains("code") || paramName.contains("Code")) {
            return "代码";
        } else if (paramName.contains("message") || paramName.contains("Message")) {
            return "消息";
        } else if (paramName.contains("error") || paramName.contains("Error")) {
            return "错误信息";
        } else if (paramName.contains("info") || paramName.contains("Info")) {
            return "信息";
        } else if (paramName.contains("detail") || paramName.contains("Detail")) {
            return "详细信息";
        } else if (paramName.contains("description") || paramName.contains("Description")) {
            return "描述信息";
        } else if (paramName.contains("note") || paramName.contains("Note")) {
            return "备注";
        } else if (paramName.contains("comment") || paramName.contains("Comment")) {
            return "注释";
        } else if (paramName.contains("tag") || paramName.contains("Tag")) {
            return "标签";
        } else if (paramName.contains("category") || paramName.contains("Category")) {
            return "分类";
        } else if (paramName.contains("group") || paramName.contains("Group")) {
            return "组";
        } else if (paramName.contains("user") || paramName.contains("User")) {
            return "用户对象";
        } else if (paramName.contains("role") || paramName.contains("Role")) {
            return "角色";
        } else if (paramName.contains("permission") || paramName.contains("Permission")) {
            return "权限";
        } else if (paramName.contains("token") || paramName.contains("Token")) {
            return "令牌";
        } else if (paramName.contains("session") || paramName.contains("Session")) {
            return "会话";
        } else if (paramName.contains("cache") || paramName.contains("Cache")) {
            return "缓存";
        } else if (paramName.contains("lock") || paramName.contains("Lock")) {
            return "锁";
        } else if (paramName.contains("task") || paramName.contains("Task")) {
            return "任务";
        } else if (paramName.contains("job") || paramName.contains("Job")) {
            return "作业";
        } else if (paramName.contains("thread") || paramName.contains("Thread")) {
            return "线程";
        } else if (paramName.contains("pool") || paramName.contains("Pool")) {
            return "池";
        } else if (paramName.contains("queue") || paramName.contains("Queue")) {
            return "队列";
        } else if (paramName.contains("stack") || paramName.contains("Stack")) {
            return "栈";
        } else if (paramName.contains("buffer") || paramName.contains("Buffer")) {
            return "缓冲区";
        } else if (paramName.contains("stream") || paramName.contains("Stream")) {
            return "流";
        } else if (paramName.contains("channel") || paramName.contains("Channel")) {
            return "通道";
        } else if (paramName.contains("socket") || paramName.contains("Socket")) {
            return "套接字";
        } else if (paramName.contains("connection") || paramName.contains("Connection")) {
            return "连接";
        } else if (paramName.contains("driver") || paramName.contains("Driver")) {
            return "驱动";
        } else if (paramName.contains("adapter") || paramName.contains("Adapter")) {
            return "适配器";
        } else if (paramName.contains("wrapper") || paramName.contains("Wrapper")) {
            return "包装器";
        } else if (paramName.contains("proxy") || paramName.contains("Proxy")) {
            return "代理";
        } else if (paramName.contains("decorator") || paramName.contains("Decorator")) {
            return "装饰器";
        } else if (paramName.contains("observer") || paramName.contains("Observer")) {
            return "观察者";
        } else if (paramName.contains("strategy") || paramName.contains("Strategy")) {
            return "策略";
        } else if (paramName.contains("template") || paramName.contains("Template")) {
            return "模板";
        } else if (paramName.contains("factory") || paramName.contains("Factory")) {
            return "工厂";
        } else if (paramName.contains("singleton") || paramName.contains("Singleton")) {
            return "单例";
        } else {
            // Default description based on type
            switch (paramType) {
                case "String":
                    return "字符串参数";
                case "int":
                case "Integer":
                    return "整数参数";
                case "long":
                case "Long":
                    return "长整数参数";
                case "double":
                case "Double":
                    return "双精度浮点数参数";
                case "float":
                case "Float":
                    return "单精度浮点数参数";
                case "boolean":
                case "Boolean":
                    return "布尔值参数";
                case "char":
                case "Character":
                    return "字符参数";
                case "byte":
                case "Byte":
                    return "字节参数";
                case "short":
                case "Short":
                    return "短整数参数";
                default:
                    return "参数";
            }
        }
        
        // Default description based on type
        switch (paramType) {
            case "String":
                return "字符串参数";
            case "int":
            case "Integer":
                return "整数参数";
            case "long":
            case "Long":
                return "长整数参数";
            case "double":
            case "Double":
                return "双精度浮点数参数";
            case "float":
            case "Float":
                return "单精度浮点数参数";
            case "boolean":
            case "Boolean":
                return "布尔值参数";
            case "char":
            case "Character":
                return "字符参数";
            case "byte":
            case "Byte":
                return "字节参数";
            case "short":
            case "Short":
                return "短整数参数";
            default:
                return "参数";
        }
    }
    
    /**
     * Generates a return value description based on the return type.
     * This is a simplified implementation that could be enhanced with more
     * sophisticated analysis.
     */
    private static String generateReturnDescription(String returnType) {
        switch (returnType) {
            case "String":
                return "返回字符串结果";
            case "int":
            case "Integer":
                return "返回整数结果";
            case "long":
            case "Long":
                return "返回长整数结果";
            case "double":
            case "Double":
                return "返回双精度浮点数结果";
            case "float":
            case "Float":
                return "返回单精度浮点数结果";
            case "boolean":
            case "Boolean":
                return "返回布尔值结果";
            case "char":
            case "Character":
                return "返回字符结果";
            case "byte":
            case "Byte":
                return "返回字节结果";
            case "short":
            case "Short":
                return "返回短整数结果";
            case "void":
                return "无返回值";
            default:
                if (returnType.startsWith("List<") || returnType.startsWith("ArrayList<") || 
                    returnType.startsWith("LinkedList<")) {
                    return "返回" + returnType + "类型的列表";
                } else if (returnType.startsWith("Set<") || returnType.startsWith("HashSet<") || 
                           returnType.startsWith("TreeSet<")) {
                    return "返回" + returnType + "类型的集合";
                } else if (returnType.startsWith("Map<") || returnType.startsWith("HashMap<") || 
                           returnType.startsWith("TreeMap<")) {
                    return "返回" + returnType + "类型的映射";
                } else if (returnType.startsWith("Collection<")) {
                    return "返回" + returnType + "类型的集合";
                } else {
                    return "返回" + returnType + "类型的对象";
                }
        }
    }
    
    /**
     * Generates an exception description based on the exception type.
     * This is a simplified implementation that could be enhanced with more
     * sophisticated analysis.
     */
    private static String generateExceptionDescription(String exceptionType) {
        if (exceptionType.contains("Exception")) {
            return "当发生" + exceptionType.substring(0, exceptionType.indexOf("Exception")) + "相关错误时抛出";
        } else {
            return "当发生" + exceptionType + "相关错误时抛出";
        }
    }
}
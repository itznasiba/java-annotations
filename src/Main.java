import Entity.User;
import Services.WorkService;
import annotations.InputChecker;
import annotations.LogExecutionTime;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;

void main() throws Exception {

    List<Class<?>> allProjectClasses = scanFolders();


for (Class<?> clas:allProjectClasses){
    if(clas.getName().contains("Main")|| clas.isAnnotation()){
        continue;
    }
    System.out.println(clas.getSimpleName());

    for (java.lang.reflect.Method method : clas.getDeclaredMethods()){
        if (method.isAnnotationPresent(LogExecutionTime.class)) {
            System.out.println(" Yes, this method has the @LogExecutionTime sticker!");
            long startTime = System.currentTimeMillis();

            Object serviceInstance=clas.getDeclaredConstructor().newInstance();

            method.invoke(serviceInstance);
            long endTime = System.currentTimeMillis();
            long executionTime = endTime - startTime;
            System.out.println(" Task finished! It took exactly: " + executionTime + " ms\n");
        }
    }

    for (Field field:clas.getDeclaredFields()){
        if (field.isAnnotationPresent(InputChecker.class)) {
            System.out.println(" Sticker found @" + InputChecker.class.getSimpleName()
                    + " on field: '" + field.getName());

            try{
                Object temporaryInstance=clas.getDeclaredConstructor(String.class)
                        .newInstance("invalid-email.com");
                field.setAccessible(true);
                String emailValue=(String) field.get(temporaryInstance);
                if (emailValue == null || !emailValue.contains("@")) {
                    System.out.println(" [Validation Error] Field '" + field.getName() + "' value (" + emailValue + ") is missing an '@' symbol!");
                } else {
                    System.out.println(" [Validation Success] Field '" + field.getName() + "' is valid.");
                }
            }catch(NoSuchMethodException e){
                System.out.println("[Engine Warning] Skipped auto-check: No String constructor.");
            }
        }
    }
    System.out.println();
}
    System.out.println("Framework finished running all automated rules!");

}


List<Class<?>> scanFolders() throws Exception{
    List<Class<?>>classes=new ArrayList<>();
    ClassLoader classLoader = Thread.currentThread().getContextClassLoader();

    URL rootResource = classLoader.getResource("");
    if (rootResource==null) return classes;

    File rootDirectory= new File(rootResource.getFile());
    findClassesInDirectory(rootDirectory, "", classes);

    return classes;

}

void findClassesInDirectory(File directory, String packageName, List<Class<?>> classes) throws Exception{
    if (!directory.exists()) return;

    File[] files = directory.listFiles();
    if(files==null)return;

    for (File file : files){
        if(file.isDirectory()){
            String subPackageName = packageName.isEmpty() ? file.getName() : packageName + "."+file.getName();
            findClassesInDirectory(file, subPackageName, classes);
        }else if (file.getName().endsWith(".class")){
            String className = packageName.isEmpty()
            ?file.getName().substring(0, file.getName().length()-6)
            :packageName+"."+file.getName().substring(0,file.getName().length()-6);

            classes.add(Class.forName(className));
        }
    }
}

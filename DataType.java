public enum DataType {
    INT(Integer.class),
    STRING(String.class),
    DOUBLE(Double.class),
    BOOLEAN(Boolean.class);
    
    private final Class<?> classe_Java;
    
    DataType(Class<?> classe_Java){
        this.classe_Java=class_Java;
    }
}

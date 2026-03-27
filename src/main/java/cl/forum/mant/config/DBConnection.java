package cl.forum.mant.config;

import cl.forum.mant.config.annotations.ClassNameResultSet;
import cl.forum.mant.exception.AppException;
import io.agroal.api.AgroalDataSource;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.java.Log;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Parameter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cl.forum.mant.config.methods.Methods.createSqlQuery;
import static cl.forum.mant.config.methods.Methods.registerAndSetParameters;

@ApplicationScoped
@Transactional
@RequiredArgsConstructor
@Log(topic = "DBConnection")
public class DBConnection {

    private final AgroalDataSource dataSource;

    private static Constructor<?> getFirstConstructor(Class<?> clazz) {
        Constructor<?>[] constructors = clazz.getDeclaredConstructors();
        if (constructors.length == 0) {
            throw new IllegalStateException(String.format("No constructor has been found for class %s", clazz.getName()));
        }

        return constructors[0];
    }

    public Map<String, Object> callStoreProcedure(Object obj, String procedure) {
        log.info("prepare to execute procedure: " + procedure);
        String query = createSqlQuery(obj, procedure);
        log.info("query to execute : " + query);
        try (Connection conn = dataSource.getConnection(); CallableStatement cs = conn.prepareCall(query, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY)) {
            registerAndSetParameters(cs, obj, log);
            Map<String, Object> result = new HashMap<>();
            boolean execute = cs.execute();

            if (execute) {
                log.info("Procedure executed");

                boolean hasResultSet = true;
                int resultSetIndex = 1;
                while (hasResultSet) {
                    ResultSet resultSet = cs.getResultSet();
                    ResultSetMetaData metaData = resultSet.getMetaData();
                    String javaClassName = createJavaClass(obj, metaData, resultSetIndex);

                    log.info("response: " + extractSimpleClassName(javaClassName));

                    List<Object> resultList = processResultSet(resultSet, javaClassName);

                    String key = extractSimpleClassName(javaClassName);
                    result.put(convertToCamelCase(key), resultList);

                    hasResultSet = cs.getMoreResults();

                    resultSetIndex++;
                }
            }


            return result;
        } catch (Exception ex) {
            log.warning(ex.getMessage());

            throw new AppException("Fallo la connexion con la base de datos, no se ejecuto la consulta: " + procedure);


        }


    }


    @SneakyThrows
    private String createJavaClass(Object pkg, ResultSetMetaData metaData, int idx) {

        String packageName = pkg.getClass().getPackage().getName();


        ClassNameResultSet annotation = pkg.getClass().getAnnotation(ClassNameResultSet.class);


        String absolutePath = new File("").getAbsolutePath() + "/src/main/java/";

        String classname = annotation.value()[idx - 1];
        String fullyQualifiedClassName = packageName + "." + classname;
        String fileName = absolutePath + packageName.replaceAll("\\.", "/") + File.separator + classname + ".java";

        if (isClassExist(fullyQualifiedClassName)) {

            return fullyQualifiedClassName;
        }

        Path path = Paths.get(fileName);

        int columns = metaData.getColumnCount();

        String source = " (";


        for (int i = 1; i <= columns; i++) {
            String column = metaData.getColumnName(i);
            String columnType = metaData.getColumnTypeName(i);
            source = switch (columnType) {
                case "boolean", "Boolean" -> source.concat("") + "boolean " + column + ",";
                case "bigint", "Bigint", "int", "Integer" -> source.concat("") + "int " + column + ",";
                case "datetime2", "datetime", "date", "String", "nvarchar", "varchar", "char" ->
                        source.concat("") + "String " + column + ",";
                default -> source.concat("") + "Object " + column + ",";
            };

        }


        source = source.substring(0, source.length() - 1).concat(")");
        String sourceCode = "package " + packageName + ";\n" + "\npublic record " + classname + source + "{}";

        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {

            writer.write(sourceCode);

        } catch (IOException e) {
            log.info(e.getMessage());
        }

        return fullyQualifiedClassName;


    }

    String extractSimpleClassName(String javaClassName) {
        String[] values = javaClassName.split("\\.");
        return values[values.length - 1];
    }

    private String convertToCamelCase(String key) {
        return key.substring(0, 1).toLowerCase() + key.substring(1);
    }

    @SneakyThrows()
    private List<Object> processResultSet(ResultSet resultSet, String javaClassName) {
        List<Object> resultList = new ArrayList<>();
        while (resultSet.next()) {
            Class<?> clazz = findClass(javaClassName);
            Constructor<?> constructor = getFirstConstructor(clazz);
            List<Object> constructorArguments = new ArrayList<>();

            for (Parameter parameter : constructor.getParameters()) {
                constructorArguments.add(getParameterValue(resultSet, parameter));
            }


            Object instance = constructor.newInstance(constructorArguments.toArray());
            resultList.add(instance);
        }
        return resultList;
    }

    @SneakyThrows
    private Object getParameterValue(ResultSet resultSet, Parameter parameter) {
        String name = parameter.getName();
        String typeName = parameter.getType().getName();
        return switch (typeName) {
            case "java.lang.String" -> resultSet.getString(name);
            case "int" -> resultSet.getInt(name);
            default -> resultSet.getObject(name);
        };
    }


    private boolean isClassExist(String javaClass) {

        try {

            findClass(javaClass);
            return true;
        } catch (Exception ignore) {
            return false;
        }
    }

    //NOSONAR
    private Class<?> findClass(String javaClass) throws ClassNotFoundException {

        return Class.forName(javaClass);
    }
}
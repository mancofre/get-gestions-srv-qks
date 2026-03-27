package cl.forum.mant.config.methods;

import cl.forum.mant.config.annotations.RegisterSpParam;
import cl.forum.tex.config.model.SpParams;
import cl.forum.mant.exception.AppException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Parameter;
import java.sql.CallableStatement;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static cl.forum.mant.config.constants.Constants.*;

public class Methods {

    private Methods() {

    }

    public static String createGetterName(String fieldName) {
        return new StringBuilder(fieldName).deleteCharAt(0).insert(0, Character.toUpperCase(fieldName.charAt(0))).insert(0, "get").toString();
    }

    public static Object getFieldValue(Field field, Object obj) {

        try {
            String getterName = createGetterName(field.getName());
            return obj.getClass().getDeclaredMethod(getterName).invoke(obj);
        } catch (Exception ignore) {
            return null;
        }


    }

    public static Object getParameterValue(String parameter, Object obj) {

        try {

            return obj.getClass().getDeclaredMethod(parameter).invoke(obj);
        } catch (Exception ignore) {
            return null;
        }


    }

    public static int setType(String type) {


        return switch (type) {
            case BOOLEAN_PRIMITIVE -> Types.BOOLEAN;
            case INT_PRIMITIVE -> Types.INTEGER;
            case DOUBLE_PRIMITIVE -> Types.DOUBLE;
            case STRING -> Types.VARCHAR;
            default -> Types.JAVA_OBJECT;
        };
    }

    public static List<SpParams> registerSpParameters(Object parameters) {

        Constructor<?>[] declaredConstructors = parameters.getClass().getDeclaredConstructors();
        return Arrays.stream(declaredConstructors[0].getParameters()).map(parameter -> {

            RegisterSpParam registerParam = parameter.getAnnotation(RegisterSpParam.class);

            String name = registerParam.name();
            boolean isOutput = registerParam.output();

            return SpParams.builder().name(name).value(getParameterValue(parameter.getName(), parameters)).type(getType(parameter)).output(isOutput).build();

        }).toList();

    }


    public static String getType(Parameter parameter) {
        String[] split = parameter.getType().getName().split("\\.");

        String className = split.length == 1 ? split[0] : split[2];
        return switch (className) {
            case BOOLEAN_PRIMITIVE, BOOLEAN -> BOOLEAN_PRIMITIVE;
            case INT_PRIMITIVE, INTEGER -> INT_PRIMITIVE;
            case DOUBLE_PRIMITIVE, DOUBLE -> DOUBLE_PRIMITIVE;
            case STRING -> STRING;
            default -> OBJECT;
        };
    }

    public static void registerAndSetParameters(CallableStatement cstmt, Object params, Logger log) {

        log.info("params to execute procedure");


        for (SpParams param : registerSpParameters(params)) {

            String name = param.getName();
            String type = param.getType();
            Object value = param.getValue();

            try {
                if (!param.isOutput()) {
                    cstmt.setObject(name, value);
                } else {
                    cstmt.registerOutParameter(name, setType(type));

                }

                log.info(">" + name + " : " + value);
            } catch (SQLException e) {
                throw new AppException(e.getMessage());
            }
        }
    }


    @SuppressWarnings("unchecked")
    private static LinkedHashMap<String, Object> mapperBody(Object body) {

        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);


        return mapper.convertValue(body, LinkedHashMap.class);
    }


    public static boolean isMap(Object obj) {

        return obj.getClass().getTypeName().contains("java.util.LinkedHashMap");
    }


    public static String createSqlQuery(Object obj, String procedure) {
        if (obj == null) {
            return "{call " + procedure + "()}";
        }


        String qMark;
        if (isMap(obj)) {
            Map<String, Object> map = mapperBody(obj);
            qMark = createQMark(map.keySet().toArray());
            return "{call " + procedure + "(" + qMark + ")}";
        } else {
            qMark = createQMark(obj.getClass().getDeclaredFields());
        }


        return "{call " + procedure + "(" + qMark + ")}";


    }

    public static String createSqlQuery(String procedure) {


        return "{call " + procedure + "()}";


    }


    private static String createQMark(Object[] objects) {
        return Stream.of(objects).map(e -> "?").collect(Collectors.joining(","));
    }


    public static String defaultCastValue(String value) {


        return value == null ? "" : value;
    }
}

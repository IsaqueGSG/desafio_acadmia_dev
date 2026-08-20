package util;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.stream.Collectors;

public class GenericCsvExporter {
    
    public static <T> String exportToCsv(Collection<T> items, String[] fieldsToExport) {
        if (items == null || items.isEmpty()) {
            return "Nenhum dado para exportar.";
        }

        StringBuilder csv = new StringBuilder();
        csv.append(String.join(",", fieldsToExport)).append("\n");

        for (T item : items) {
            String[] values = new String[fieldsToExport.length];
            for (int i = 0; i < fieldsToExport.length; i++) {
                try {
                    Field field = item.getClass().getDeclaredField(fieldsToExport[i]);
                    field.setAccessible(true);
                    Object value = field.get(item);
                    values[i] = value != null ? value.toString() : "";
                } catch (NoSuchFieldException | IllegalAccessException e) {
                    values[i] = "N/A";
                }
            }
            csv.append(String.join(",", values)).append("\n");
        }

        return csv.toString();
    }
}
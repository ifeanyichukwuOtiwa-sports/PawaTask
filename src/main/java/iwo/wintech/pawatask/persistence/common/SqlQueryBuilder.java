package iwo.wintech.pawatask.persistence.common;

import lombok.Getter;
import org.springframework.util.Assert;

import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class SqlQueryBuilder {
    private final String baseQuery;
    private String orderBy = "";
    private final List<String> clauses = new LinkedList<>();
    @Getter
    private final Map<String, Object> params = new LinkedHashMap<>();

    public SqlQueryBuilder(final String baseQuery, final String initialMandatoryClause) {
        Assert.hasText(initialMandatoryClause, "Mandatory clause must not be empty");
        clauses.add(initialMandatoryClause);
        this.baseQuery = baseQuery;
    }

    public SqlQueryBuilder orderBy(String orderBy) {
        this.orderBy = " ORDER BY " + orderBy;
        return this;
    }

    public <T> SqlQueryBuilder addCondition(final String clause, final String paramName, final T value, final Function<T, Object> mapper) {
        if (value != null && (!(value instanceof String s) || !s.isBlank())) {
            clauses.add(clause);
            params.put(paramName, mapper.apply(value));
        }
        return this;
    }

    public String build() {
        return baseQuery + " WHERE " + String.join(" AND ", clauses);
    }
}

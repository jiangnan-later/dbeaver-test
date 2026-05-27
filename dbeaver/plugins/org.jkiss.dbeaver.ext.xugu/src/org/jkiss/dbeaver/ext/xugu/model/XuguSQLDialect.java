/*
 * DBeaver - Universal Database Manager
 * Copyright (C) 2010-2026 DBeaver Corp and others
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.jkiss.dbeaver.ext.xugu.model;

import org.jkiss.code.NotNull;
import org.jkiss.dbeaver.ext.generic.model.GenericSQLDialect;
import org.jkiss.dbeaver.model.exec.jdbc.JDBCDatabaseMetaData;
import org.jkiss.dbeaver.model.exec.jdbc.JDBCSession;
import org.jkiss.dbeaver.model.impl.jdbc.JDBCDataSource;
import org.jkiss.dbeaver.model.sql.SQLConstants;

import java.util.Arrays;

/**
 * Xugu SQL dialect
 */
public class XuguSQLDialect extends GenericSQLDialect {

    private static final String[] EXEC_KEYWORDS = new String[]{"CALL", "EXEC", "EXECUTE"};

    private static final String[][] XUGU_BEGIN_END_BLOCK = new String[][]{
            {SQLConstants.BLOCK_BEGIN, SQLConstants.BLOCK_END},
            {"IF", SQLConstants.BLOCK_END + " IF"},
            {"LOOP", SQLConstants.BLOCK_END + " LOOP"},
            {SQLConstants.KEYWORD_CASE, SQLConstants.BLOCK_END},
    };

    public XuguSQLDialect() {
        super("Xugu", "xugu");
    }

    @Override
    public String[][] getBlockBoundStrings() {
        return XUGU_BEGIN_END_BLOCK;
    }

    @Override
    public void initDriverSettings(JDBCSession session, JDBCDataSource dataSource, JDBCDatabaseMetaData metaData) {
        super.initDriverSettings(session, dataSource, metaData);
        addFunctions(Arrays.asList(
                // Number Functions
                "ABS", "ACOS", "ASIN", "ATAN", "ATAN2", "CEIL", "COS", "COSH", "COT",
                "DEGREES", "EXP", "FLOOR", "GREATEST", "LEAST", "LN", "LOG", "LOG10",
                "MOD", "PI", "POWER", "RADIANS", "RAND", "ROUND", "SIGN", "SIN", "SINH",
                "SQRT", "TAN", "TANH", "TRUNC",
                // String Functions
                "ASCII", "CHAR", "CHAR_LENGTH", "CHARACTER_LENGTH", "CHR", "CONCAT",
                "CONCAT_WS", "DIFFERENCE", "INITCAP", "INSERT", "INSTR", "LCASE",
                "LEFT", "LENGTH", "LOCATE", "LPAD", "LTRIM", "OCTET_LENGTH",
                "POSITION", "REPEAT", "REPLACE", "REVERSE", "RIGHT", "RPAD", "RTRIM",
                "SOUNDEX", "SPACE", "SUBSTR", "SUBSTRING", "TRIM", "UCASE", "UPPER", "LOWER",
                // Null Functions
                "COALESCE", "IFNULL", "ISNULL", "NULLIF", "NVL",
                // Date Functions
                "CURRENT_DATE", "CURRENT_TIME", "CURRENT_TIMESTAMP", "DATEADD",
                "DATEDIFF", "DATEPART", "EXTRACT", "GETDATE", "NOW", "SYSDATE",
                // Conversion Functions
                "CAST", "CONVERT", "TO_CHAR", "TO_DATE", "TO_NUMBER", "TO_STRING"
        ));
    }

    @Override
    public boolean supportsAliasInSelect() {
        return true;
    }

    @NotNull
    @Override
    public String[] getExecuteKeywords() {
        return EXEC_KEYWORDS;
    }

    @Override
    public String getDualTableName() {
        return "DUAL";
    }

    @Override
    public boolean supportsTableDropCascade() {
        return true;
    }
}

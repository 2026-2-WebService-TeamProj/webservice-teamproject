package com.webservice.travel.global.config;

import org.hibernate.dialect.MariaDBDialect;
import org.hibernate.engine.jdbc.dialect.spi.DialectResolutionInfo;

/**
 * 학교 DB(MariaDB 10.1)용 Hibernate 방언
 * - Hibernate 7의 MariaDBDialect는 컬럼·FK를 추가할 때 "alter table if exists ..."를 만든다.
 * - ALTER TABLE IF EXISTS는 MariaDB 10.5부터 지원돼서 10.1에서는 SQL 문법 오류가 나고,
 *   ddl-auto: update가 새 컬럼(users.password_hash)과 FK를 추가하지 못했다.
 * - "if exists" 없이 "alter table ..."로 만들도록 바꾼다.
 */
public class LegacyMariaDBDialect extends MariaDBDialect {

    public LegacyMariaDBDialect() {
        super();
    }

    public LegacyMariaDBDialect(DialectResolutionInfo info) {
        super(info);
    }

    @Override
    public boolean supportsIfExistsAfterAlterTable() {
        return false;
    }
}

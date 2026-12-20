package com.sysdesign.server

import org.junit.Assert.assertEquals
import org.junit.Test

class DbUrlTest {
    @Test fun neonUrlBecomesJdbc() {
        val (jdbc, user, pass) = Db.toJdbc("postgresql://alex:s3cr%40t@ep-cool-1234.eu-central-1.aws.neon.tech/neondb?sslmode=require")
        assertEquals("jdbc:postgresql://ep-cool-1234.eu-central-1.aws.neon.tech/neondb?sslmode=require", jdbc)
        assertEquals("alex", user)
        assertEquals("s3cr@t", pass)
    }

    @Test fun missingSslModeDefaultsToRequire() {
        val (jdbc, _, _) = Db.toJdbc("postgres://u:p@host:5432/db")
        assertEquals("jdbc:postgresql://host:5432/db?sslmode=require", jdbc)
    }
}

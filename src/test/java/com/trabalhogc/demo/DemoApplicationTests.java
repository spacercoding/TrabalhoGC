package com.trabalhogc.demo;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Disabled("Requer instância de banco de dados PostgreSQL ativa para teste de inicialização do contexto")
class DemoApplicationTests {

	@Test
	void contextLoads() {
	}

}

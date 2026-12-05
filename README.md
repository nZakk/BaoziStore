BaoziStore
API REST para uma loja de baozi: cadastro de clientes e produtos e registro de pedidos, com validação de estoque. Projeto da faculdade, feito com Java 25 e Spring Boot.


O que a API faz
Cadastra, lista, busca e remove clientes. A data de cadastro (clienteDesde) é preenchida pelo servidor.
Cadastra, lista, busca e remove produtos, com preço e indicação de estoque.
Registra pedidos ligando um cliente a um produto, com quantidade.
Regras de negócio
Um pedido só é criado se o cliente e o produto existirem. Se não existirem, a resposta é 404 Not Found.
Produto sem estoque não pode ser pedido. Nesse caso, a resposta é 409 Conflict.
Os dados de entrada são validados com Bean Validation: nome obrigatório, preço positivo e quantidade positiva. Se a validação falhar, a resposta é 400 Bad Request.
O id enviado no corpo é ignorado na criação, para que um registro existente não seja sobrescrito.
Tecnologias
Java 25, Spring Boot 4 (Spring Web MVC, Spring Data JPA, Bean Validation)
H2 (banco em arquivo, com console web)
JUnit 5, Mockito e AssertJ
Maven, GitHub Actions
Estrutura
controller/   recebe as requisições HTTP e devolve os status corretos
service/      regras de negócio (estoque, existência de cliente e produto)
repository/   acesso a dados com Spring Data JPA
model/        entidades JPA: Cliente, Produto, Pedido
Como rodar
Pré-requisito: JDK 25.

./mvnw spring-boot:run
A API sobe em http://localhost:8080. O console do H2 fica em http://localhost:8080/h2-console (JDBC URL jdbc:h2:file:./data/storedb, usuário sa).

Para rodar os testes:

./mvnw test
Endpoints
Método	Rota	Descrição
POST	/clientes	Cria um cliente
GET	/clientes	Lista os clientes
GET	/clientes/{id}	Busca um cliente
DELETE	/clientes/{id}	Remove um cliente
POST	/produtos	Cria um produto
GET	/produtos	Lista os produtos
GET	/produtos/{id}	Busca um produto
DELETE	/produtos/{id}	Remove um produto
POST	/pedidos	Cria um pedido
GET	/pedidos	Lista os pedidos
GET	/pedidos/{id}	Busca um pedido
DELETE	/pedidos/{id}	Remove um pedido
Exemplo de uso
# cria um cliente
curl -X POST localhost:8080/clientes -H "Content-Type: application/json" \
  -d '{"nome": "Ana"}'

# cria um produto em estoque
curl -X POST localhost:8080/produtos -H "Content-Type: application/json" \
  -d '{"nome": "Baozi de porco", "preco": 12.50, "estoque": true}'

# faz um pedido
curl -X POST localhost:8080/pedidos -H "Content-Type: application/json" \
  -d '{"cliente": {"id": 1}, "produto": {"id": 1}, "quantidade": 2}'
Testes
PedidoServiceTest testa a regra principal com Mockito: o pedido é salvo quando há estoque, é recusado com 409 quando não há, e nada é salvo quando o cliente não existe. Também cobre os casos de 404 na busca e na exclusão.

Próximos passos
Trocar o estoque booleano por quantidade e dar baixa ao criar o pedido
Usar DTOs de entrada e saída em vez de expor as entidades
Adicionar endpoints de atualização (PUT)
Tratar erros num @RestControllerAdvice com um formato de resposta padronizado
Calcular e guardar o valor total e a data do pedido

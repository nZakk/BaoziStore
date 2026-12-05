package dev.isaac.store.service;
 
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
 
import java.math.BigDecimal;
import java.util.Optional;
 
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
 
import dev.isaac.store.model.Cliente;
import dev.isaac.store.model.Pedido;
import dev.isaac.store.model.Produto;
import dev.isaac.store.repository.PedidoRepository;
 
@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {
 
    @Mock
    private PedidoRepository pedidoRepository;
 
    @Mock
    private ClienteService clienteService;
 
    @Mock
    private ProdutoService produtoService;
 
    @InjectMocks
    private PedidoService pedidoService;
 
    private Cliente cliente;
    private Produto produto;
 
    @BeforeEach
    void setUp() {
        cliente = new Cliente();
        cliente.setId(1L);
        cliente.setNome("Ana");
 
        produto = new Produto();
        produto.setId(10L);
        produto.setNome("Baozi de porco");
        produto.setPreco(new BigDecimal("12.50"));
    }
 
    private Pedido novoPedido() {
        Cliente refCliente = new Cliente();
        refCliente.setId(1L);
        Produto refProduto = new Produto();
        refProduto.setId(10L);
 
        Pedido pedido = new Pedido();
        pedido.setId(99L);
        pedido.setCliente(refCliente);
        pedido.setProduto(refProduto);
        pedido.setQuantidade(2);
        return pedido;
    }
 
    @Test
    void criarSalvaPedidoQuandoProdutoTemEstoque() {
        produto.setEstoque(true);
        when(clienteService.buscarPorId(1L)).thenReturn(cliente);
        when(produtoService.buscarPorId(10L)).thenReturn(produto);
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));
 
        Pedido salvo = pedidoService.criar(novoPedido());
 
        assertThat(salvo.getId()).isNull();
        assertThat(salvo.getCliente()).isSameAs(cliente);
        assertThat(salvo.getProduto()).isSameAs(produto);
        assertThat(salvo.getQuantidade()).isEqualTo(2);
    }
 
    @Test
    void criarRecusaPedidoQuandoProdutoSemEstoque() {
        produto.setEstoque(false);
        when(clienteService.buscarPorId(1L)).thenReturn(cliente);
        when(produtoService.buscarPorId(10L)).thenReturn(produto);
 
        assertThatThrownBy(() -> pedidoService.criar(novoPedido()))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
                        .isEqualTo(HttpStatus.CONFLICT));
 
        verify(pedidoRepository, never()).save(any());
    }
 
    @Test
    void criarPropagaErroQuandoClienteNaoExiste() {
        when(clienteService.buscarPorId(1L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente não encontrado"));
 
        assertThatThrownBy(() -> pedidoService.criar(novoPedido()))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Cliente não encontrado");
 
        verify(pedidoRepository, never()).save(any());
    }
 
    @Test
    void buscarPorIdRetorna404QuandoPedidoNaoExiste() {
        when(pedidoRepository.findById(5L)).thenReturn(Optional.empty());
 
        assertThatThrownBy(() -> pedidoService.buscarPorId(5L))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
                        .isEqualTo(HttpStatus.NOT_FOUND));
    }
 
    @Test
    void deletarRetorna404QuandoPedidoNaoExiste() {
        when(pedidoRepository.existsById(5L)).thenReturn(false);
 
        assertThatThrownBy(() -> pedidoService.deletar(5L))
                .isInstanceOf(ResponseStatusException.class);
 
        verify(pedidoRepository, never()).deleteById(any());
    }
}
 

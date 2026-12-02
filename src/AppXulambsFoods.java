import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class AppXulambsFoods {
    private Dados<Pedido> listaPedidos;
    private Dados<Cliente> listaClientes;

    void limparTela() {
        IO.print("\033[H\033[2J");
    }

    void pausa(){
        IO.readln("Digite <ENTER> para continuar");
        limparTela();
    }

    int lerNumero(String mensagem){
        return Integer.parseInt(IO.readln(mensagem));
    }

    void config(){
        List<Cliente> tempClientes = GeradorClientes.gerarClientes();
        listaClientes = new Dados<>(tempClientes);
        List<Pedido> tempPedidos= 
        GeradorPedidos.gerarPedidos(LocalDate.now().minusDays(300), LocalDate.now(), tempClientes, 10);
        listaPedidos = new Dados<>(tempPedidos);
    }

    void cabecalho(){
        limparTela();
        IO.println("XULAMBS FOODS - v0.8");
        IO.println("=====================");
        IO.println("Pizzas vendidas hoje: " +
                    Pizza.getPizzasVendidas());
    }

    int exibirMenu() {
        cabecalho();
        IO.println("1 - Abrir pedido");
        IO.println("2 - Alterar pedido");
        IO.println("3 - Relatório de um pedido");
        IO.println("4 - Encerrar pedido");
        IO.println("===========================");
        IO.println("5 - Lista clientes");
        IO.println("6 - Atualizar categorias");
        IO.println("7 - Encerrar expediente");
        IO.println("8 - Total gasto pelos clientes");
        IO.println("9 - Total vendido por dia");
        IO.println("0 - Sair");
        return lerNumero("Digite sua opção: ");
    }

    private void listarClientes(){
        cabecalho();
        IO.println("Lista de clientes Xulambs:");
        IO.println(listaClientes);
    }
    private IProduto comprarSobremesa() {
        ESobremesa[] sobremesas = ESobremesa.values();
        cabecalho();
        IO.println("Sobremesas Xulâmbicas:");
        for (int i = 0; i < sobremesas.length; i++) {
            IO.println(i+1 + " - "+sobremesas[i]);
        }
        int opcao = lerNumero("Sua escolha:");
        return sobremesas[opcao-1];
    }
   
    private IPersonalizavel incluirIngredientes(IPersonalizavel item){
        int adicionais = lerNumero("Quantos ingredientes? ");
        try {
            item.adicionarIngredientes(adicionais);    
        } catch (IllegalArgumentException e) {
            IO.println(e.getMessage());
        } catch (IllegalStateException e){
            IO.println(e.getMessage());
        }
        return item;
    }

    private IPersonalizavel comprarSanduiche() {
        cabecalho();
        IO.println("Comprando um Xulambs Super Burger:");
        
        Sanduiche sanduiche = new Sanduiche();

        String querCombo = IO.readln("Quer combo com fritas?(s/n)");
        if(querCombo.toLowerCase().equals("s"))
            sanduiche.setCombo(true);

        return sanduiche;
    }

    Pizza comprarPizza(){
        cabecalho();
        Pizza novaPizza = new Pizza();

        EBorda borda = escolherBorda();
        novaPizza.adicionarBorda(borda);
        
        exibirRelatorio(novaPizza);
        return novaPizza;
    }

    EBorda escolherBorda(){
        EBorda[] bordas = EBorda.values();
        int i = 1;
        IO.println("Escolha sua borda: ");
        for (EBorda eBorda : bordas) {
            IO.println(String.format("%d - Borda %s", i, eBorda.getNome()));
            i++;
        }
        int escolha = lerNumero("Digite sua opção: ");
        return bordas[escolha-1];
    }
   
    void armazenarPedido(Pedido pedido){
        listaPedidos.adicionarDados(pedido);
    }

    PedidoEntrega criarPedidoEntrega(){
        String dist = IO.readln("Qual a distância da entrega? ");
        double distancia = Double.parseDouble(dist);
        return new PedidoEntrega(distancia);
    }
    
    Pedido escolherTipoPedido(){
        cabecalho();
        IO.println("Escolha o tipo do pedido: ");
        IO.println("1 - Local ");
        IO.println("2 - Para entrega");
        int escolha = lerNumero("Digite sua opção: ");
        return switch (escolha) {
            case 1 -> new PedidoLocal(LocalDate.now());
            case 2 -> criarPedidoEntrega();
            default -> null;
        };
    }
   
    void abrirPedido(){
        Pedido novoPedido = escolherTipoPedido();
        String novoItem;
        do {
            IProduto produto = comprarProduto();
            novoPedido.adicionarItem(produto);
            novoItem = IO.readln("Algo mais? (s/n)");
        } while (novoItem.equals("s"));
        exibirRelatorio(novoPedido);
        armazenarPedido(novoPedido);
    }

    private IProduto comprarProduto() {
        cabecalho();
        IO.println("Escolha seu produto:");
        IO.println("1 - Pizzas");
        IO.println("2 - Sanduíches");
        IO.println("3 - Sobremesas");
        int escolha = lerNumero("Sua escolha: ");
        return switch(escolha){
            case 1,2 -> comprarPersonalizavel(escolha);
            case 3 -> comprarSobremesa();
            default -> null;
        };
    }
    
    

    private IProduto comprarPersonalizavel(int escolha) {
        IPersonalizavel item = switch(escolha){
            case 1 -> comprarPizza();
            case 2 -> comprarSanduiche();
            default -> null;
        };
        incluirIngredientes(item);
        return (IProduto)item;
    }

    void alterarPedido(){
        int codigo = lerNumero("Código do pedido: ");
        Pedido buscado = listaPedidos.localizar(codigo);
        if(buscado != null){
            Pizza pizza = comprarPizza();
            buscado.adicionarItem(pizza);
            exibirRelatorio(buscado);
        }
    }

    void relatorioPedido(){
       int codigo = lerNumero("Código do pedido: ");
        Pedido buscado = listaPedidos.localizar(codigo);
         if(buscado != null){
            exibirRelatorio(buscado);
        }
    }

     void encerrarPedido(){
        int codigo = lerNumero("Código do pedido: ");
        Pedido buscado = listaPedidos.localizar(codigo);
        int codCli = lerNumero("Código do cliente: ");
        
        Cliente cliente = listaClientes.localizar(codCli);
        if(buscado != null){
            buscado.fecharPedido();
            if(cliente != null)
                cliente.registrarPedido(buscado);
            exibirRelatorio(buscado);
        }
    }

    Object localizar(List<?> lista, String classe){
        cabecalho();
        IO.println("LOCALIZAÇÃO\n");
        int codigo = lerNumero("Código do "+classe+": ");
        Object localizado = null;
        for (int i = 0; i < lista.size() && localizado == null; i++) {
            Object candidato = lista.get(i);
            if(candidato.hashCode() == codigo){
                localizado = candidato;
            }
        }
        return localizado;            
    }

    void exibirRelatorio(Object objeto){
        cabecalho();
        IO.println("RELATÓRIO:\n");
        String mensagem = "Objeto não encontrado";
        if(objeto != null)
            mensagem = objeto.toString();
       
        IO.println(mensagem);
    }

   
    void atualizarClientes(){
        cabecalho();
        Consumer<Cliente> codigo =
                (cli) -> cli.atualizarCategoria();
        
        listaClientes.atualizar(codigo);
        
        IO.println("Categorias de fidelidade atualizadas!");
    }

    void main(){
        int opcao;
        config();
        do {
            opcao = exibirMenu();
            switch (opcao) {
                case 1 -> abrirPedido();
                case 2 -> alterarPedido();
                case 3 -> relatorioPedido();
                case 4 -> encerrarPedido();
                case 5 -> listarClientes();
                case 6 -> atualizarClientes();
                case 7 -> encerrarExpediente();
                case 8 -> totalClientes();
                case 9 -> totalPedidosDia();
                case 0 -> IO.println("Encerrando!");
                default -> IO.println("Opção inválida");
            }   
            pausa(); 
        } while (opcao != 0);
    }

    private void totalClientes() {
        cabecalho();
        IO.println("Total gasto pelos clientes:");
        Function<Cliente, Double> funcao = 
                                    (c) -> c.totalGasto();
        double valor = listaClientes.totalizar(funcao);
        IO.println(String.format("R$ %.2f", valor));
    }

    private LocalDate converterData(){
        String data = IO.readln("Digite a data (dd/mm/aaaa): ");
        String[] pedacos = data.split("/");
        int dia = Integer.parseInt(pedacos[0]);
        int mes = Integer.parseInt(pedacos[1]);
        int ano = Integer.parseInt(pedacos[2]);
        return LocalDate.of(ano, mes, dia);
    }
    private void totalPedidosDia() {
        cabecalho();
        IO.println("Total vendido por dia");
        String data = IO.readln("Digite a data (dd/mm/aaaa): ");
        Predicate<Pedido> condicao = 
            (ped) -> ped.toString().contains(data);
        Function<Pedido, Double> funcao = p -> p.precoAPagar();

        double valor = listaPedidos.totalComFiltro(condicao, funcao);
        IO.println(String.format("R$ %.2f", valor));
    }

    private void exemploComparador(){
        Comparator<Cliente> comparacao = 
            (o1, o2) ->  {
                double dif = o1.totalGasto() - o2.totalGasto();
                if(dif > 0)
                    return 1;
                else 
                    return -1;
            };
        Cliente ordemAlfabetica = listaClientes.maior(comparacao);
    }

    private void encerrarExpediente() {
        cabecalho();
        IO.println("Encerrando todos os pedidos:");
        Consumer<Pedido> acao = (ped) -> ped.fecharPedido();
        listaPedidos.atualizar(acao);    
    }
}
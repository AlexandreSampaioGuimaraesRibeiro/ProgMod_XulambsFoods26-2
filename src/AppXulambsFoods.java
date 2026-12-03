import java.sql.ClientInfoStatus;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class AppXulambsFoods {
    //#region atributos
    private Dados<Pedido> todosOsPedidos;
    private Dados<Cliente> todosOsClientes;
    private List<Cliente> listaClientes;
    private List<Pedido> listaPedidos;
    //#endregion
    
    //#region utilidades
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
    //#endregion

    //#region config
    void config(){
         listaClientes = GeradorClientes.gerarClientes();
        todosOsClientes = new Dados<>(listaClientes);
        listaPedidos = 
        GeradorPedidos.gerarPedidos(LocalDate.now().minusDays(300), LocalDate.now(), listaClientes, 10);
        todosOsPedidos = new Dados<>(listaPedidos);
    }
    //#endregion

    //#region CLI
    void cabecalho(){
        limparTela();
        IO.println("XULAMBS FOODS - v0.9");
        IO.println("=====================");
        IO.println("Pizzas vendidas hoje: " +
                    Pizza.getPizzasVendidas());
    }

    int exibirMenu() {
        cabecalho();
        IO.println("=======PEDIDOS=============");
        IO.println("1 - Abrir pedido");
        IO.println("2 - Alterar pedido");
        IO.println("3 - Relatório de um pedido");
        IO.println("4 - Fechar pedido");
        IO.println("5 - Encerrar expediente");
        IO.println("=======CLIENTES============");
        IO.println("6 - Lista clientes");
        IO.println("7 - Histórico de cliente");
        IO.println("8 - Atualizar categorias");
        IO.println("=======RELATÓRIOS============"); 
        IO.println("9 - Total gasto pelos clientes");
        IO.println("10 - Total vendido ");
        IO.println("11 - Valor médio de pedido ");
        IO.println("12 - Pedido mais caro ");
        IO.println("13 - Cliente com menos gastos ");
        IO.println("14 - Proporção de clientes Pleno ");
        IO.println("15 - Quantidade de pedidos nos últimos dias ");
        IO.println("16 - Pedidos de um dia ordenados por valor ");
        IO.println("17 - Pedidos com doce de leite ordenados por valor ");
        IO.println("============================="); 
        IO.println("0 - Sair");
        return lerNumero("Digite sua opção: ");
    }

    void exibirRelatorio(Object objeto){
        cabecalho();
        IO.println("RELATÓRIO:\n");
        String mensagem = "Objeto não encontrado";
        if(objeto != null)
            mensagem = objeto.toString();
       
        IO.println(mensagem);
    }

    //#endregion

    //#region pedidos e produtos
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
        todosOsPedidos.adicionarDados(pedido);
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
        Pedido buscado = todosOsPedidos.localizar(codigo);
        if(buscado != null){
            Pizza pizza = comprarPizza();
            buscado.adicionarItem(pizza);
            exibirRelatorio(buscado);
        }
    }

    void relatorioPedido(){
       int codigo = lerNumero("Código do pedido: ");
        Pedido buscado = todosOsPedidos.localizar(codigo);
        exibirRelatorio(buscado);
    }

     void encerrarPedido(){
        int codigo = lerNumero("Código do pedido: ");
        Pedido buscado = todosOsPedidos.localizar(codigo);
        int codCli = lerNumero("Código do cliente: ");
        
        Cliente cliente = todosOsClientes.localizar(codCli);
        if(buscado != null){
            buscado.fecharPedido();
            if(cliente != null)
                cliente.registrarPedido(buscado);
        }
        exibirRelatorio(buscado);
    }

    private void encerrarExpediente() {
        cabecalho();
        IO.println("Encerrando todos os pedidos:");
        Consumer<Pedido> acao = (ped) -> ped.fecharPedido();
        todosOsPedidos.atualizar(acao);    
    }
    //#endregion

    //#region clientes
    void atualizarClientes(){
        cabecalho();
        Consumer<Cliente> codigo =
                (cli) -> cli.atualizarCategoria();
        
        todosOsClientes.atualizar(codigo);
        
        IO.println("Categorias de fidelidade atualizadas!");
    }
    //#endregion clientes

    //#region relatorios
    private void relatorioDoceDeLeite() {     //stream
    cabecalho();
        String data = IO.readln("Digite a data (dd/mm/aaaa): ");
        Predicate<Pedido> condicao = 
            (ped) -> ped.toString().contains(data);
        Predicate<Pedido> doceDeLeite = 
            (ped) -> ped.toString().contains("Doce de leite");
        
        Comparator<Pedido> comparacao = 
                (p1,p2) -> p1.precoAPagar() > p2.precoAPagar()? 1: -1;
        String resultado = listaPedidos.stream()
                                .filter(condicao)
                                .filter(doceDeLeite)
                                .sorted(comparacao)
                                .map(p -> p.toString())
                                .reduce( (st1, st2) -> st1+"\n"+st2)
                                .orElse("Sem pedidos neste dia");
        IO.println(resultado);
    
    
    }

    private void pedidosRecentes() {          //stream
       cabecalho();    
       IO.println("Quantidade de pedidos recentes: ");
       int quantDias = lerNumero("Antecedência: ");
       LocalDate hoje = LocalDate.now();
       Predicate<Pedido> anteriores = 
            (p -> p.getData().until(hoje, ChronoUnit.DAYS) <= quantDias);

       long quantidade = listaPedidos.stream()
                                    .filter(anteriores)
                                    .count();
        IO.println(quantidade + " pedidos");
    }

    private void listarClientes(){
        cabecalho();
        IO.println("Lista de clientes Xulambs:");
        IO.println(todosOsClientes);
    }

    private void clientesPleno() {            //stream
        cabecalho();
        IO.println("Proporção de Xulambs Pleno no Xulambs Foods:");
        Predicate<Cliente> pleno = c -> c.toString().contains("Pleno");
        long quantosPlenos =    listaClientes.stream()
                                             .filter(pleno)
                                             .count();
        double proporcao = (double)quantosPlenos / listaClientes.size();
        IO.println(String.format("%.2f %%", proporcao*100));
    }

     private void clienteAlfabetico() {            //stream
         cabecalho();
        IO.println("Cliente que gastou menos: ");
        Comparator<Cliente> comparacao =
                (c1, c2) -> c1.toString().compareTo(c2.toString());
        
        Cliente menor = listaClientes.stream()
                                     .min(comparacao)
                                     .orElse(null);
        exibirRelatorio(menor);   
    }

    private void clienteMenorGasto() {            //stream
         cabecalho();
        IO.println("Cliente que gastou menos: ");
        Comparator<Cliente> comparacao =
                (c1, c2) -> c1.totalGasto() > c2.totalGasto() ? 1 : -1;
        
        Cliente menor = listaClientes.stream()
                                     .min(comparacao)
                                     .orElse(null);

        exibirRelatorio(menor);   
    }

    private void pedidoCaro() {               //dados
        cabecalho();
        IO.println("Pedido mais caro: ");
        Comparator<Pedido> comparacao =
                (p1, p2) -> p1.precoAPagar() > p2.precoAPagar() ? 1 : -1;

        exibirRelatorio(todosOsPedidos.maior(comparacao));
    }

    private void valorMedio() {       //dados
        cabecalho();
        IO.println("Total vendido pelo restaurante: ");
        Function<Pedido, Double> funcao = p -> p.precoAPagar();
        double valor = todosOsPedidos.media(funcao);
        IO.println(String.format("R$ %.2f", valor));
    }

    private void totalVendido() {     //dados
        cabecalho();
        IO.println("Total vendido pelo restaurante: ");
        Function<Pedido, Double> funcao = p -> p.precoAPagar();
        double valor = todosOsPedidos.totalizar(funcao);
        IO.println(String.format("R$ %.2f", valor));
    }

    private void buscarCliente() {
        cabecalho();
        IO.println("Dados de um cliente");
        int registro = lerNumero("Código do cliente: ");
        int tipo = lerNumero("1 - Resumo || 2 - Histórico --> ");
        Cliente cliente = todosOsClientes.localizar(registro);
       
        if(tipo == 1)
            exibirRelatorio(cliente);
        else{
            Optional<Cliente> localizado = Optional.ofNullable(cliente);
            localizado.ifPresentOrElse(c -> IO.println(c.relatorioPedidos()),
                                       ()->IO.println("Não encontrado"));
        }
    }

    private void totalClientes() {
        cabecalho();
        IO.println("Total gasto pelos clientes:");
        Function<Cliente, Double> funcao = 
                                    (c) -> c.totalGasto();
        double valor = todosOsClientes.totalizar(funcao);
        IO.println(String.format("R$ %.2f", valor));
    }

    private void pedidosDiaOrdenados() {        //stream
        cabecalho();
        String data = IO.readln("Digite a data (dd/mm/aaaa): ");
        Predicate<Pedido> condicao = 
            (ped) -> ped.toString().contains(data);
        Comparator<Pedido> comparacao = 
                (p1,p2) -> p1.precoAPagar() > p2.precoAPagar()? 1: -1;
        String resultado = listaPedidos.stream()
                                .filter(condicao)
                                .sorted(comparacao)
                                .map(p -> p.toString())
                                .reduce( (st1, st2) -> st1+"\n"+st2)
                                .orElse("Sem pedidos neste dia");
        IO.println(resultado);
        
    }
   //#endregion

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
                case 5 -> encerrarExpediente();
                case 6 -> listarClientes();
                case 7 -> buscarCliente();
                case 8 -> atualizarClientes();
                case 9 -> totalClientes();
                case 10 -> totalVendido();
                case 11 -> valorMedio();
                case 12 -> pedidoCaro();
                case 13 -> clienteMenorGasto();
                case 14 -> clientesPleno();
                case 15 -> pedidosRecentes();
                case 16 -> pedidosDiaOrdenados();
                case 17 -> relatorioDoceDeLeite();
                case 0 -> IO.println("Encerrando!");
                default -> IO.println("Opção inválida");
            }   
            pausa(); 
        } while (opcao != 0);
    }
   
}
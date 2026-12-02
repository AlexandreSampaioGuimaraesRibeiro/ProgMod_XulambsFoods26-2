import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class Dados<T> {

    Map<Integer, T> meusDados;

    public Dados(){
        meusDados = new HashMap<>();
    }

    public Dados(List<T> lista){
        meusDados = new HashMap<>();
        for (T dado : lista) {
            meusDados.put(dado.hashCode(), dado);  
        }
        
    }
    
    public int adicionarDados(T novoDado){
        if(novoDado == null)
            throw new IllegalArgumentException();
        meusDados.put(novoDado.hashCode(),novoDado);
        return meusDados.size();
    }

    public T localizar(int codigo){
        return meusDados.get(codigo);
        // T buscado = null;
        // for (int i = 0; i < meusDados.size() && buscado == null; i++) {
        //     T candidato = meusDados.get(i);
        //     if(candidato.hashCode() == codigo)
        //         buscado = candidato;
        // }
        // return buscado;
    }

    public String toString(){
        StringBuilder nBuilder = new StringBuilder();
        for (T dado : meusDados.values()) {
            nBuilder.append(dado+"\n");
        }
        return nBuilder.toString();
    }

    public void atualizar(Consumer<T> codigo) {
        for (T dado : meusDados.values()) {
            codigo.accept(dado);
        }
    }

    public double totalizar(Function<T, Double> funcao) {
        Collection<T> lista = meusDados.values();
        return lista.stream()
                    .mapToDouble( d -> funcao.apply(d))
                    .sum();

        // double resposta = 0;
        // for (T dado : meusDados) {
        //     resposta += funcao.apply(dado);
        // }    
        // return resposta;
    }

    public double media(Function<T, Double> funcao) {
        Collection<T> lista = meusDados.values();
        return lista.stream()
                    .mapToDouble( d -> funcao.apply(d))
                    .average()
                    .orElse(0);
    }
    public double totalComFiltro(Predicate<T> condicao,
                                 Function<T, Double> funcao) {
        double resposta = 0d;
        for (T dado : meusDados.values()) {
            if(condicao.test(dado))
                resposta += funcao.apply(dado);
        }    
        return resposta;
    }

    public T maior(Comparator<T> comparacao){
        return meusDados.values().stream()
                         .max(comparacao)
                         .orElseGet(null);
    }
}

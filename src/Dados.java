import java.util.LinkedList;
import java.util.List;
import java.util.function.Consumer;

public class Dados<T> {

    List<T> minhaLista;

    public Dados(){
        minhaLista = new LinkedList<>();
    }

    public Dados(List<T> lista){
        minhaLista = lista;
    }
    
    public int adicionarDados(T novoDado){
        if(novoDado == null)
            throw new IllegalArgumentException();
        minhaLista.add(novoDado);
        return minhaLista.size();
    }

    public T localizar(int codigo){
        T buscado = null;
        for (int i = 0; i < minhaLista.size() && buscado == null; i++) {
            T candidato = minhaLista.get(i);
            if(candidato.hashCode() == codigo)
                buscado = candidato;
        }
        return buscado;
    }

    public String toString(){
        StringBuilder nBuilder = new StringBuilder();
        for (T dado : minhaLista) {
            nBuilder.append(dado+"\n");
        }
        return nBuilder.toString();
    }

    public void atualizar(Consumer<T> codigo) {
        for (T dado : minhaLista) {
            codigo.accept(dado);
        }
    }
}

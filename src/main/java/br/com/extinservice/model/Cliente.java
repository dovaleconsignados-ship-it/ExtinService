package br.com.extinservice.model;

/** Cliente da empresa (RF001). */
public record Cliente(int id, String nome, String tipo, String documento,
                      String telefone, String email, String endereco, String cidade) {

    // o JComboBox usa o toString pra mostrar o item
    @Override
    public String toString() { return nome; }
}

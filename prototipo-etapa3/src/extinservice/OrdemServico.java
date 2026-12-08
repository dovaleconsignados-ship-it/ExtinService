package extinservice;

import java.text.SimpleDateFormat;
import java.util.Date;

// classe da Ordem de Serviço - junta cliente, extintor e o servico contratado
public class OrdemServico {

    // contador pra gerar o numero da OS sozinho (comeca em 1)
    private static int proximoNumero = 1;

    private final int numero;
    private final Cliente cliente;
    private final Extintor extintor;
    private final String tipoServico;
    private final double valor;
    private final String dataCriacao;
    private String status; // "Aberta" ou "Concluída"

    public OrdemServico(Cliente cliente, Extintor extintor, String tipoServico, double valor) {
        this.numero = proximoNumero++;
        this.cliente = cliente;
        this.extintor = extintor;
        this.tipoServico = tipoServico;
        this.valor = valor;
        this.status = "Aberta";
        this.dataCriacao = new SimpleDateFormat("dd/MM/yyyy").format(new Date());
    }

    public int getNumero() {
        return numero;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Extintor getExtintor() {
        return extintor;
    }

    public String getTipoServico() {
        return tipoServico;
    }

    public double getValor() {
        return valor;
    }

    public String getDataCriacao() {
        return dataCriacao;
    }

    public String getStatus() {
        return status;
    }

    public void concluir() {
        this.status = "Concluída";
    }

    // formata o numero da OS tipo 0001, 0002...
    public String getNumeroFormatado() {
        return String.format("%04d", numero);
    }
}

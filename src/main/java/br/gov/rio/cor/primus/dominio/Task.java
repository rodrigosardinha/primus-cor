package br.gov.rio.cor.primus.dominio;

import org.json.JSONArray;
import org.json.JSONObject;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.util.Date;

@MappedSuperclass
public class Task implements Comparable<Task> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Temporal(TemporalType.TIMESTAMP)
    private Date inicio;

    @NotNull
    @Column(length = 5000)
    private String descricao;

    @Column(length = 500)
    private String info;

    public Date getInicio() {
        return inicio;
    }

    public void setInicio(Date inicio) {
        this.inicio = inicio;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public void adicionarInfo(JSONObject jsonObject) {
        JSONArray jsonArray = new JSONArray();
        if (this.info != null) {
            jsonArray = new JSONArray(this.info);
        }
        jsonArray.put(jsonObject);
        this.info = jsonArray.toString();
    }

    public JSONArray obterInfo() {
        if (this.info == null) {
            return new JSONArray();
        }
        return new JSONArray(this.info);
    }

    @Override
    public int compareTo(Task o) {
        try {
            int result = this.inicio.compareTo(o.getInicio());
            if (result == 0) {
                result = this.descricao.compareTo(o.getDescricao());
            }
            return result;
        } catch (Exception e) {
            return 0;
        }
    }

    public String getClassName() {
        return "Task";
    }

    public String getColorCss() {
        return "row_atividade_atrasada";
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}

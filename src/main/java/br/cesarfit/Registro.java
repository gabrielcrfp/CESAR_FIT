package br.cesarfit;
import jakarta.persistence.*;
@Entity public class Registro {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 public String tipo, nome, estado;
 @Column(length=4000) public String detalhe;
 @ElementCollection @CollectionTable(name="registro_campos",joinColumns=@JoinColumn(name="registro_id")) @MapKeyColumn(name="campo") @Column(name="conteudo",length=2000) public java.util.Map<String,String> campos=new java.util.HashMap<>();
 public double valor; public Long referencia;
 public Registro(){}
 public Registro(String t,String n,double v,Long r,String e,String d){tipo=t;nome=n;valor=v;referencia=r;estado=e;detalhe=d;}
}

package modelo.jbs;

import modelo.Usuario;
import java.io.Serializable;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.servlet.http.HttpSession;
import modelo.Cliente;

@Named("oLogin")
@RequestScoped
public class LoginJB implements Serializable {
    private static final long serialVersionUID = 1L;
    private String cve;
    private String pwd;

    @Inject
    Identificado oIdentificado;

    public String getCve(){return cve;}
    public void setCve(String value){cve = value;}
    public String getPwd(){return pwd;}
    public void setPwd(String value){pwd = value;}

    public String login() {
        FacesContext facesContext = FacesContext.getCurrentInstance();
        Usuario oUsu = new Cliente();
        String sRet = "index";

        oUsu.setClave(cve);
        oUsu.setPsswd(pwd);
        try {
            if(oUsu.buscarCvePwd()) {
                oIdentificado.setUsuario(oUsu);
            } else {
                oUsu = new Usuario();
                oUsu.setClave(cve);
                oUsu.setPsswd(pwd);
                if (oUsu.buscarCvePwd()){
                    oIdentificado.setUsuario(oUsu);
                } else {
                    facesContext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Usuario o contraseña incorrectos", null));
                    sRet = null;
                }
            }
        } catch(Exception e) {
            facesContext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "No fue posible iniciar sesión, intente más tarde", null));
            sRet = null;
            e.printStackTrace();
        }
        return sRet;
    }
    public String logout(){
        FacesContext facesContext = FacesContext.getCurrentInstance();
        HttpSession session =
        (HttpSession)facesContext.getExternalContext().
        getSession(false);
        oIdentificado.setUsuario(null);
        if (session != null){
            session.invalidate();
        }
        return "index";
    }
}

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package br.gov.rio.cor.primus.recursos.api;

import javax.ws.rs.core.Application;
import java.util.Set;

/**
 *
 * @author marcio
 */
@javax.ws.rs.ApplicationPath("api")
public class ApplicationConfig extends Application {

    @Override
    public Set<Class<?>> getClasses() {
        Set<Class<?>> resources = new java.util.HashSet<Class<?>>();
        addRestResourceClasses(resources);
        return resources;
    }

    /**
     * Do not modify addRestResourceClasses() method.
     * It is automatically populated with
     * all resources defined in the project.
     * If required, comment out calling this method in getClasses().
     */
    private void addRestResourceClasses(Set<Class<?>> resources) {
        resources.add(br.gov.rio.cor.primus.recursos.api.AtividadeResourceAPI.class);
        resources.add(br.gov.rio.cor.primus.recursos.api.CredenciaisResourceAPI.class);
        resources.add(br.gov.rio.cor.primus.recursos.api.DemandaResourceAPI.class);
        resources.add(br.gov.rio.cor.primus.recursos.api.InstalacaoResourceAPI.class);
        resources.add(br.gov.rio.cor.primus.recursos.api.PlanilhaResourceAPI.class);
        resources.add(br.gov.rio.cor.primus.recursos.api.RegiaoResourceAPI.class);
        resources.add(br.gov.rio.cor.primus.recursos.api.AgendadorResourceAPI.class);
        resources.add(br.gov.rio.cor.primus.recursos.api.SistemaResourceAPI.class);
        resources.add(br.gov.rio.cor.primus.recursos.api.WorkspaceResourceAPI.class);
    }
    
}

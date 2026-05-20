/* iap.js — Esqueleto de IAP para Capacitor/Android
   Usa cordova-plugin-purchase (store) cuando está disponible.
   En navegador funciona en modo simulado.
*/
(function(global){
  const IAP = {
    products: [
      {id: 'vml.hints.3', alias: 'hints3', type: 'consumable'}
    ],
    init(){
      if(window.store){
        // registrar productos
        this.products.forEach(p=>{
          window.store.register({id: p.id, alias: p.alias, type: window.store.CONSUMABLE});
        });
        window.store.ready(()=>{console.log('Store ready');});
        window.store.error(err=>{console.warn('Store error', err);});
      } else {
        console.log('IAP: store plugin no disponible, usando modo simulado');
      }
    },
    async buyHints(){
      // Prefer native Capacitor plugin if available
      try{
        if(window.Capacitor && window.Capacitor.Plugins && window.Capacitor.Plugins.BillingPlugin){
          // call native plugin buy method
          await window.Capacitor.Plugins.BillingPlugin.buy({ productId: 'vml.hints.3' });
          // native flow will trigger purchaseCompleted event; return native marker
          return {native:true, id:'vml.hints.3'};
        }
      }catch(e){console.warn('Capacitor buy error', e)}

      if(window.store){
        return new Promise((resolve,reject)=>{
          const id='vml.hints.3';
          window.store.order(id);
          window.store.when(id).approved(p=>{try{p.finish();}catch(e){};resolve({native:true, id});});
          window.store.when(id).cancelled(()=>reject(new Error('cancelled')));
          window.store.when(id).error(err=>reject(err));
        });
      } else {
        // simular compra en navegador
        return new Promise(resolve=>{
          setTimeout(()=>resolve({simulated:true, quantity:3}),800);
        });
      }
    },
    restore(){
      if(window.store){
        window.store.refresh();
      } else {
        console.log('IAP restore (simulado)');
      }
    }
  };

  // exponer globalmente
  global.IAP = IAP;
  // auto-init si está Cordova/Capacitor
  document.addEventListener('deviceready',()=>IAP.init(),false);
  // en web también inicializar para debug
  window.addEventListener('load',()=>{if(!window.store) console.log('IAP: web load');});
})(window);

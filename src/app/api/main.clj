(ns app.api.main 
  (:gen-class)
  (:require [ring.adapter.jetty :refer [run-jetty]]
            [ring.middleware.cors :refer [wrap-cors]]
            [reitit.ring :as ring]
            [ring.middleware.params :refer [wrap-params]]
            [muuntaja.core]
            [reitit.ring.middleware.muuntaja :as muuntaja]
            [reitit.coercion.malli :as malli]
            [reitit.ring.coercion :as rrc]
            [migratus.core :as migratus]
            [app.api.db :as db]
            [app.api.routes :as routes]))

(defn merge-form-and-body [handler]
  (fn [req]
    (let [merged (merge (:form-params req) (:body-params req))]
      (handler (assoc req :body-params merged)))))

(defn app []
  (ring/ring-handler
    (ring/router
      routes/table 
      {:data {:coercion malli/coercion
              :middleware
                [[wrap-cors :access-control-allow-origin [#".*"]
                            :access-control-allow-methods
                              [:get :post :put :delete :options]]
                 wrap-params
                 muuntaja/format-middleware
                 merge-form-and-body
                 rrc/coerce-exceptions-middleware
                 rrc/coerce-request-middleware
                 rrc/coerce-response-middleware]
              :muuntaja muuntaja.core/instance}})
    (ring/routes
      (ring/create-resource-handler {:path "/"}) ; Serves from resources/public
      (ring/create-default-handler)))) ; 404 handler

(defn -main [& args]
  (migratus/init db/migration-config)
  (migratus/migrate db/migration-config)
  (let [port 3000]
    (println (str "[PROD] Server starting on http://localhost:" port))
    (run-jetty (app) {:port port :join? false})))

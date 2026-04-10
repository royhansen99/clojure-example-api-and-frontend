(ns user
  (:require [ring.adapter.jetty :refer [run-jetty]]
            [ring.middleware.reload :refer [wrap-reload]]
            [migratus.core :as migratus]
            [app.api.main :as app]
            [app.api.db :as db]
            [malli.dev :as dev]
            [malli.dev.pretty :as pretty])) 

(defn -main [& args]
  (migratus/init db/migration-config)
  (migratus/migrate db/migration-config)
  (dev/start! {:report (pretty/reporter)})
  (let [port 3000
        dev-app (wrap-reload
                  (fn [req] ((app/app) req))
                  {:dirs ["src"]})]
    (println (str "[DEV] Server starting on http://localhost:" port))
    (run-jetty dev-app {:port port :join? false})))

(-main)

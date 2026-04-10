(ns app.api.db
  (:require [hikari-cp.core :as cp]
            [next.jdbc :as jdbc]
            [next.jdbc.result-set :as rs]))

(defonce config 
  {:jdbc-url "jdbc:sqlite:./db.sqlite" 
   :connection-init-sql "PRAGMA busy_timeout = 10000;"
   :maximum-pool-size 10})

(defonce datasource (cp/make-datasource config))

(defonce migration-config
  {:store :database
   :migration-dir "migrations"
   :db {:datasource datasource}})

(defn execute! [q]
  (jdbc/execute!
    datasource
    q 
    {:return-keys true
     :builder-fn rs/as-unqualified-lower-maps}))

(defn execute-one! [q]
  (jdbc/execute-one!
    datasource
    q 
    {:return-keys true
     :builder-fn rs/as-unqualified-lower-maps}))

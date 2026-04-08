(defproject clojure-api "0.1.0-SNAPSHOT"
  :description "API REST com Ring e Compojure"
  :url "https://example.com/FIXME"
  :license {:name "EPL-2.0 OR GPL-2.0-or-later WITH Classpath-exception-2.0"
            :url "https://www.eclipse.org/legal/epl-2.0/"}
  :dependencies [[org.clojure/clojure "1.12.2"]
                 [compojure "1.7.1"]
                 [ring/ring-jetty-adapter "1.12.2"]
                 [ring/ring-json "0.5.1"]
                 [com.github.seancorfield/next.jdbc "1.3.939"]
                 [org.xerial/sqlite-jdbc "3.45.3.0"]
                 [buddy/buddy-hashers "2.0.167"]
                 [buddy/buddy-auth "3.0.323"]]
  :main clojure-api.core
  :repl-options {:init-ns clojure-api.core})

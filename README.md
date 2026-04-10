# clojure-example-api-and-frontend

This is an example fullstack application written in Clojure,  
utilizing Clojure/Clojurescript for backend and frontend.

This project was not created using a template, which means every single file has been written  
100% from scratch.

I've tried to keep things as functional and simple as possible, making sure almost everything  
is passed through functional arguments to keep everything easily testable in isolation.

Dependencies are kept as small as possible, only using exactly what is needed.  

There is some type checking at application boundaries, since Clojure doesn't have type-safety.

The frontend uses Replicant/hiccup, with a single atom to contain all state.  
I have "services-wrappers" that will perform http-requests and will update the app-state-atom  
with results.  

This is not intended to be a complete application and I haven't put any thought into having  
a nice looking UI for the frontend.  


### (MacOS) Installing clojure and setting up dev environment 

Install clojure:  
`brew install clojure` 
`brew install clojure/tools/clojure`

Install frontend dependencies:  
`npm install`


### Commands 

Run api prod:  
`clj -M:api`

Run api dev:  
`clj -M:api-dev`

Run client dev:  
`npx shadow-cljs watch app`

Build client for prod:  
`npx shadow-cljs release app`


### Preview/testing 

API is available on:  
http://localhost:3000

Frontend is available on:  
http://localhost:8080


### Vim

Plugin for interacting with repl in Vim:  
https://github.com/tpope/vim-fireplace

Vim-fireplace automatically connects to nrepl when running the backend/api.  

When also running the shadowjs/clojurescript frontend, you must manually  
type these commands in vim to connect to the secondary clojurescript repl:  
`:Connect 3333 src/app/client`   
`:Piggieback :app`

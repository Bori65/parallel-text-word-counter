## Parallel Text Word Counter

This project reads two text files from separate servers and counts the most common words.

# How to Run

### 1. Start the Servers
Each server serves one text file. Run two servers in separate terminals:

```bash
java MyServer 5000 frankenstein.txt
java MyServer 5001 dracula.txt
```
### 1. Run the Client
The client connects to both servers and counts words:
```bash
java MyClient
```

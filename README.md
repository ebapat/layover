# Layover

A Java command-line tool that ranks my travel bucket list using real airline route data and scoring weights I can change.

## The Problem

I love traveling, geography, and sports, and I have a long bucket list of places to visit, like stadiums, national parks, and big cities. As a college student with limited money and break time, I have no good way to decide which trip to take next, because booking sites show prices but not which trip is the best use of my time and budget. Layover scores every place on my list using cost, travel time, connections, new countries gained, and how much I want to go, and it shows how the ranking changes when my priorities change.

## How It Works

![System diagram](docs/system-diagram.png)

1. **Load.** At startup Layover reads the OpenFlights airport and route files into a graph, where airports are nodes and direct flights are edges. It also reads my bucket list, my visited list, and my settings.
2. **Route.** For each destination it finds a route from my home airport using two algorithms:
   - **Breadth-first search (BFS)** finds the route with the fewest flights.
   - **Dijkstra's algorithm** finds the route with the fewest miles, using haversine distances between airports.
3. **Score.** Each trip gets an estimated cost, travel time, and number of connections. These are scaled to 0-1 and combined with my weights into a score out of 100.
4. **Explore.** A sensitivity option re-ranks the same trips with each weight ignored or tripled, so I can see whether my top pick holds up.

Everything the user can change (home airport, destinations, visited places, weights) lives in files in `data/` and can also be edited from the menu. Nothing about my own airport or list is hard-coded, so anyone can use their own.

## Features

- Rank every bucket list trip from your home airport
- Look up the fewest-flights and shortest-miles route between any two airports
- Add, remove, and list destinations, each with a 1-10 "how much I want to go" rating
- Mark places as visited (visited places are skipped, and their countries stop counting as "new")
- Change the five scoring weights
- **Weight sensitivity:** see how the ranking changes under different priorities

## Tech Stack

- **Language:** Java 17
- **Libraries:** Java standard library only (no external packages)
- **Data storage:** plain files in `data/`: CSV for the lists and `config.properties` for settings
- **Data source:** [OpenFlights](https://openflights.org/data.html) airports and routes, downloaded once and stored in `data/` so the program works offline
- **Tools:** Git and GitHub, VS Code

## Setup

You need Java 17 or newer and Git. Works on macOS and Linux. On Windows, use Git Bash or WSL.

1. **Check Java.** In a terminal, run:
   ```bash
   java -version
   ```
   It should show version 17 or higher. If not, install the Temurin JDK from [adoptium.net](https://adoptium.net).
2. **Clone the repo:**
   ```bash
   git clone https://github.com/ebapat/layover.git
   cd layover
   ```
3. **Run it:**
   ```bash
   ./run.sh
   ```
   If you get "permission denied", run `bash run.sh` instead.

`run.sh` compiles the code into an `out/` folder and starts the menu. No other install or API key is needed.

On the first run with no home airport set, it asks for one (for example `IND`) and saves it.

## Example Run

The output below comes from my own bucket list ratings in `data/bucket_list.csv`, with home airport `IND`. In this run I used menu option 7 to set the **connections** weight to 9, so trips with no stops rank highest. Your numbers will depend on your own ratings and weights.

Choose option `1` to rank trips:

```
Weights: cost=1.0, time=1.0, connections=9.0, new_countries=1.0, interest=1.0
Rank Destination        Code    Miles Est. cost  Hours Score  Route
1    New York           JFK       663      $195    1.3  91.5  IND > JFK
2    Boston             BOS       816      $213    1.6  85.8  IND > BOS
3    San Francisco      SFO      1939      $330    3.9  85.6  IND > SFO
4    Grand Canyon       PHX      1486      $293    3.0  85.2  IND > PHX
5    Los Angeles        LAX      1810      $320    3.6  84.3  IND > LAX
6    Vancouver          YVR      1934      $462    5.4  53.8  IND > MSP > YVR  (new country)
7    Smoky Mountains    TYS       585      $246    2.7  51.6  IND > ATL > TYS
...
14   Juneau Alaska      JNU      2801      $631    8.6   7.2  IND > ORD > SEA > JNU
Costs are rough estimates from distance, not real fares.
```

Choose option `2` and enter `HNL` as the destination (press Enter for "from" to use your home airport):

```
From airport code (Enter for IND):
To airport code: HNL
Fewest flights: IND > ORD > HNL (4415 miles, 1 stop)
Shortest miles: IND > DEN > HNL (4334 miles, 1 stop)
```

The two answers differ: both use one stop, but the second route is about 80 miles shorter.

Choose option `9` to test your priorities:

```
Weights: cost=1.0, time=1.0, connections=9.0, new_countries=1.0, interest=1.0
Your current top picks: New York, Boston, San Francisco

  What if I...             Top picks
  ignore cost              New York, San Francisco, Grand Canyon
  triple cost              New York, Boston, Grand Canyon
  ignore time              New York, San Francisco, Grand Canyon
  triple time              New York, Boston, Grand Canyon
  ignore connections       New York, Vancouver, Smoky Mountains
  triple connections       New York, Boston, San Francisco
  ignore new_countries     New York, Boston, San Francisco
  triple new_countries     New York, Boston, San Francisco
  ignore interest          New York, Boston, Grand Canyon
  triple interest          New York, San Francisco, Grand Canyon
* = a different #1 pick than now
Your #1 pick (New York) stayed on top in 10 of 10 scenarios.
```

A line starting with `*` would mean that scenario changes the #1 pick. Here none do, so New York is a safe choice. Ignoring connections changes the rest of the top three the most.

## Configuration and Files

| File | What it holds |
|---|---|
| `data/airports.dat`, `data/routes.dat` | OpenFlights data (read-only) |
| `data/bucket_list.csv` | One destination per line: `name,airport code,interest 1-10` |
| `data/visited.csv` | One airport code per line |
| `data/config.properties` | Home airport, the five weights, and optional cost and time settings |

Optional settings in `config.properties` (defaults shown):

```
cost.base_fee=50
cost.rate_short=0.25
cost.rate_medium=0.12
cost.rate_long=0.08
time.speed_mph=500
time.layover_hours=1.5
```

## Assumptions and Limitations

- **Costs are estimates, not real fares.** There is no free, reliable flight price source, so cost is a base fee per flight plus a per-mile rate that gets cheaper on longer flights.
- **Route data is a static snapshot from around 2014.** Some airlines and routes have changed since.
- **Places that are not airports use a gateway airport.** For example, Yellowstone uses Bozeman (BZN) and the Smoky Mountains use Knoxville (TYS).
- **"New country" only looks at the destination's country,** not countries passed through on a layover.
- This is an educational project and gives no travel or financial advice.

## What Changed Since the Design Doc

- The cost estimate is a tiered formula from distance, because real prices are not available.
- The home airport and destinations are settings anyone can change, not fixed values, so the tool works for any user.
- Weight sensitivity was built as the first Schedule feature, because it answers "how does the ranking change when my priorities change?" from the original problem statement.

## Roadmap

- [x] Set up project layout and run script
- [x] CSV parser and airport loading
- [x] Route loading and flight graph
- [x] Haversine distance
- [x] BFS and Dijkstra route finding
- [x] Bucket list, visited list, and config files
- [x] Cost estimate, scoring, and ranking
- [x] Command-line menu
- [x] README and system diagram
- [x] **Schedule feature:** weight sensitivity
- [ ] Unit tests for the parser, distance, route finding, and scorer
- [ ] Multi-stop trip planner (nearest-neighbor with 2-opt)
- [ ] Travel stats (countries, continents, total distance)
- [ ] Search for an airport by city name

## Demo

[Watch the video walkthrough](https://youtu.be/cSwwG6w3750?si=5LmwIs2DU-JE630G)

## Credits

Airport and route data from [OpenFlights](https://openflights.org/data.html), used under the Open Database License.

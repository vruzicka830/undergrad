This is an improvement on the final project I did for the course ``Monte Carlo Radiation Transport'' (NE 506) in the spring of 2017 in Madison.

My goal was to look at the effect of fuel temperature, cladding material and the ratio of the unit cell pitch to fuel pin diameter (i.e., the ratio of moderator volume to fuel volume) on the resonance escape probability $p$ of a PWR unit cell. Several modifications to the original project have been made here however to make the model more realistic and correct mistakes in the calculation of $p$.

The main changes can be summarized as follows:

1. The model is now based on the geometry and materials set by the BEAVRS benchmark (as opposed to that of an imaginary reactor).

2. Thermal scattering data is now included for water, zirconium hydride and beryllium oxide (without this data, the model assumes the atoms in these molecules behave as free atoms).

3. A \texttt{TMP} card has been added to each input so that the thermal motion of the fuel atoms is actually dictated by the fuel temperature (instead of always assuming motion at 293.6~K).

4. The calculation of $p$ now counts absorptions in the cladding (which the original tallies left out).

5. We now use the usual thermal cutoff of 0.625~eV (a cutoff of 6~eV was used in the original project).

6. Each run now follows way more neutrons (30 times as many) so that the error on $p$ is below 0.001 (as opposed to around 0.004), allowing us to reliably compare $p$ for adjacent temperature values.

Programs:
- `materials.py` defines the material compositions and their sources.
- `make_inputs.py` writes the 40 inputs to `inputs/<configuration>/<temperature>K.i`.
- `run_all.sh` runs every input that has no output yet, writing `<temperature>K.o` beside it. It also sets up `PATH`, `DATAPATH` and the stack limit.
- `analyze.py` reads the outputs and writes `results.csv` and the figures in `figures/`.

The 40 runs take about 100 minutes on 8 threads.

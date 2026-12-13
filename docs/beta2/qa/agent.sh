set -e
out=$1
mkdir -p "$out"
javac -d "$out" Probe.java Sampler.java
echo 'Premain-Class: Probe' >"$out/manifest"
(cd "$out"; jar cfm probe.jar manifest Probe*.class; jar cf sampler.jar Sampler.class)

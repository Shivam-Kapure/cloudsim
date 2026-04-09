package org.cloudbus.cloudsim.examples;

import java.util.*;
import org.cloudbus.cloudsim.*;
import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.provisioners.*;

public class CloudSimExample10 {

    static class Result {
        double makespan, execTime, utilization, cost, energy;
        String name;

        Result(String name, double m, double e, double u, double c, double en) {
            this.name = name;
            makespan = m;
            execTime = e;
            utilization = u;
            cost = c;
            energy = en;
        }
    }

    public static void main(String[] args) {

        List<Result> results = new ArrayList<>();

        results.add(runSimulation("Round Robin", 1));
        results.add(runSimulation("Priority", 2));
        results.add(runSimulation("Custom", 3));

        System.out.println("\n========== FINAL COMPARISON ==========");

        for (Result r : results) {
            System.out.println(r.name +
                    " | Makespan: " + r.makespan +
                    " | Cost: " + r.cost +
                    " | Util: " + r.utilization);
        }

        Result best = Collections.min(results,
                Comparator.comparingDouble(r -> r.makespan));

        System.out.println("\n🔥 BEST POLICY: " + best.name);
    }

    private static Result runSimulation(String name, int type) {

        try {
            CloudSim.init(1, Calendar.getInstance(), false);

            for (int i = 0; i < 5; i++)
                createDatacenter("DC_" + i);

            DatacenterBroker broker = createBroker();
            int brokerId = broker.getId();

            List<Vm> vmlist = new ArrayList<>();
            for (int i = 0; i < 30; i++) {
                Vm vm = new Vm(i, brokerId, 500 + (i % 3) * 500,
                        1, 512, 1000, 10000, "Xen",
                        new CloudletSchedulerTimeShared());
                vmlist.add(vm);
            }
            broker.submitVmList(vmlist);

            List<Cloudlet> cloudletList = new ArrayList<>();
            for (int i = 0; i < 75; i++) {
                Cloudlet cl = new Cloudlet(i, 200000 + i * 10000, 1,
                        300, 300,
                        new UtilizationModelFull(),
                        new UtilizationModelFull(),
                        new UtilizationModelFull());
                cl.setUserId(brokerId);
                cloudletList.add(cl);
            }

            // ===== Scheduling =====
            if (type == 1) { // Round Robin
                int i = 0;
                for (Cloudlet cl : cloudletList) {
                    cl.setVmId(i % vmlist.size());
                    i++;
                }
            }

            else if (type == 2) { // Priority
                cloudletList.sort(Comparator.comparingLong(Cloudlet::getCloudletLength));
                int i = 0;
                for (Cloudlet cl : cloudletList) {
                    cl.setVmId(i % vmlist.size());
                    i++;
                }
            }

            else { // Custom Load Balanced
                Map<Integer, Integer> load = new HashMap<>();
                for (Vm vm : vmlist) load.put(vm.getId(), 0);

                for (Cloudlet cl : cloudletList) {
                    int best = Collections.min(load.entrySet(),
                            Map.Entry.comparingByValue()).getKey();
                    cl.setVmId(best);
                    load.put(best, load.get(best) + 1);
                }
            }

            broker.submitCloudletList(cloudletList);

            CloudSim.startSimulation();
            CloudSim.stopSimulation();

            List<Cloudlet> result = broker.getCloudletReceivedList();

            double makespan = 0, total = 0;

            for (Cloudlet cl : result) {
                makespan = Math.max(makespan, cl.getFinishTime());
                total += cl.getActualCPUTime();
            }

            double util = total / makespan;
            double cost = total * 0.2;
            double energy = total * 0.5;

            return new Result(name, makespan, total, util, cost, energy);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static Datacenter createDatacenter(String name) {

        List<Host> hostList = new ArrayList<>();

        for (int i = 0; i < 5; i++) {
            List<Pe> peList = new ArrayList<>();
            peList.add(new Pe(0, new PeProvisionerSimple(1000)));

            hostList.add(new Host(i,
                    new RamProvisionerSimple(2048),
                    new BwProvisionerSimple(10000),
                    1000000,
                    peList,
                    new VmSchedulerTimeShared(peList)));
        }

        DatacenterCharacteristics characteristics =
                new DatacenterCharacteristics(
                        "x86", "Linux", "Xen",
                        hostList, 10.0, 3.0,
                        0.05, 0.001, 0.0);

        try {
            return new Datacenter(name, characteristics,
                    new VmAllocationPolicySimple(hostList),
                    new LinkedList<Storage>(), 0);
        } catch (Exception e) {
            return null;
        }
    }

    private static DatacenterBroker createBroker() {
        try {
            return new DatacenterBroker("Broker");
        } catch (Exception e) {
            return null;
        }
    }
}
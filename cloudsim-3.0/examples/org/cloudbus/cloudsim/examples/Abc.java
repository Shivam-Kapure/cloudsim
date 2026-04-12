package org.cloudbus.cloudsim.examples;

import org.cloudbus.cloudsim.*;
import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.provisioners.BwProvisionerSimple;
import org.cloudbus.cloudsim.provisioners.PeProvisionerSimple;
import org.cloudbus.cloudsim.provisioners.RamProvisionerSimple;

import java.util.*;

public class Abc {

    public static void main(String[] args) {

        try {
            // Step 1: Initialize CloudSim
            int numUser = 1;
            Calendar calendar = Calendar.getInstance();
            boolean traceFlag = false;

            CloudSim.init(numUser, calendar, traceFlag);

            // Step 2: Create Datacenter
            Datacenter datacenter = createDatacenter("Datacenter_1");

            // Step 3: Create Broker
            DatacenterBroker broker = new DatacenterBroker("Broker");
            int brokerId = broker.getId();

            // Step 4: Create MULTIPLE VMs
            List<Vm> vmList = new ArrayList<>();

            for (int i = 0; i < 5; i++) {
                Vm vm = new Vm(
                        i, brokerId,
                        1000, // VM MIPS
                        1,
                        512,
                        1000,
                        10000,
                        "Xen",
                        new CloudletSchedulerTimeShared()
                );
                vmList.add(vm);
            }

            broker.submitVmList(vmList);

            // Step 5: Create Cloudlets and bind to VMs
            List<Cloudlet> cloudletList = new ArrayList<>();

            for (int i = 0; i < 5; i++) {
                Cloudlet cloudlet = new Cloudlet(
                        i,
                        40000, // length
                        1,
                        300,
                        300,
                        new UtilizationModelFull(),
                        new UtilizationModelFull(),
                        new UtilizationModelFull()
                );

                cloudlet.setUserId(brokerId);
                cloudlet.setVmId(i); // IMPORTANT: bind each cloudlet to different VM

                cloudletList.add(cloudlet);
            }

            broker.submitCloudletList(cloudletList);

            // Step 6: Start Simulation
            CloudSim.startSimulation();

            List<Cloudlet> resultList = broker.getCloudletReceivedList();

            CloudSim.stopSimulation();

            // Step 7: Print Results
            printResults(resultList);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= DATACENTER =================
    private static Datacenter createDatacenter(String name) {

        List<Host> hostList = new ArrayList<>();

        // Heterogeneous Hosts (Different MIPS)
        int[] mipsValues = {1000, 1500, 2000, 2500, 3000};

        for (int i = 0; i < mipsValues.length; i++) {

            List<Pe> peList = new ArrayList<>();
            peList.add(new Pe(0, new PeProvisionerSimple(mipsValues[i])));

            hostList.add(new Host(
                    i,
                    new RamProvisionerSimple(2048),
                    new BwProvisionerSimple(10000),
                    1000000,
                    peList,
                    new VmSchedulerTimeShared(peList)
            ));
        }

        String arch = "x86";
        String os = "Linux";
        String vmm = "Xen";

        DatacenterCharacteristics characteristics =
                new DatacenterCharacteristics(
                        arch, os, vmm, hostList,
                        10.0, 3.0, 0.05, 0.001, 0.0
                );

        try {
            return new Datacenter(
                    name,
                    characteristics,
                    new VmAllocationPolicySimple(hostList),
                    new LinkedList<Storage>(),
                    0
            );
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // ================= OUTPUT =================
    private static void printResults(List<Cloudlet> list) {

        System.out.println("\n========== OUTPUT ==========");
        System.out.println("Cloudlet ID\tVM ID\tExecution Time");

        for (Cloudlet cloudlet : list) {

            System.out.println(
                    cloudlet.getCloudletId() + "\t\t" +
                    cloudlet.getVmId() + "\t\t" +
                    cloudlet.getActualCPUTime()
            );
        }
    }
}